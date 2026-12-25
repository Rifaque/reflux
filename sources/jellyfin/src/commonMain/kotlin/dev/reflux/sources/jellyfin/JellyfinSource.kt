package dev.reflux.sources.jellyfin

import dev.reflux.core.intake.WebAddress
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.metadata.Description
import dev.reflux.core.source.CatalogSeason
import dev.reflux.core.model.Availability
import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.StableIds
import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioPlan
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeliveryMode
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.PlannedPlayback
import dev.reflux.core.playback.PlaybackEvidence
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.SubtitlePlan
import dev.reflux.core.playback.SubtitleStream
import dev.reflux.core.playback.TrickplayManifest
import dev.reflux.core.playback.TrickplaySource
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoPlan
import dev.reflux.core.playback.VideoProfile
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogCollection
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CollectionSource
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.NegotiatedDelivery
import dev.reflux.core.source.NegotiatingSource
import dev.reflux.core.source.CatalogSubtitle
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.SectionKind
import dev.reflux.core.source.SectionedSource
import dev.reflux.core.source.SourceSection
import dev.reflux.core.source.SourceSignInRequiredException
import dev.reflux.core.source.PlaybackEvidenceSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.core.source.SourceUserState
import dev.reflux.core.source.CopyUserState
import dev.reflux.core.source.WatchStateSyncSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Jellyfin as a Reflux source: an adapter, not the foundation.
 *
 * Jellyfin's items become catalog entries that Reflux identifies with its own rules; playback uses Jellyfin's
 * direct (static) streams so Reflux's own player, Best Version, and track logic apply. Server-side transcoding
 * is not used. `PlaybackInfo` is asked only to observe what the server would do and to name the session.
 *
 * Paths are adapter-defined locators: `items/{item}/sources/{mediaSource}` for versions,
 * `videos/{item}/{mediaSource}/subtitles/{index}/stream.{ext}` for external subtitles, and
 * `items/{item}/images/{type}` for artwork.
 */
class JellyfinSource(
    private val credentials: JellyfinCredentials,
    http: HttpFetcher,
    displayName: String = "Jellyfin",
    deviceName: String = "Reflux",
    /** Which of the server's addresses to use; one over [credentials]' addresses unless a test gives its own clock. */
    selector: dev.reflux.core.net.EndpointSelector = dev.reflux.core.net.EndpointSelector(credentials.addresses, monotonicMs),
) : CatalogSource, WatchStateSyncSource, DownloadableSource, SectionedSource, PlaybackEvidenceSource, NegotiatingSource,
    CollectionSource,
    dev.reflux.core.source.MultiAddressSource, TrickplaySource {
    private val api = JellyfinApi(selector, http, credentials.deviceId, deviceName, credentials.accessToken)
    private val startedSessions = MutableStateFlow(emptySet<String>()) // read while another thread reports

    /** What the server answered when each open playback began. */
    private val asked = mutableMapOf<String, Asked>()

    private class Asked(val answer: JellyfinPlaybackAnswer?, val authenticated: Boolean?, val delivery: DeliveryMode = DeliveryMode.DIRECT_PLAY)

    override val descriptor: SourceDescriptor = SourceDescriptor(
        id = StableIds.sourceId(TYPE, "${credentials.serverId}/${credentials.userId}"),
        type = TYPE,
        displayName = displayName,
        locality = localityOf(credentials.serverUrl),
        capabilities = setOf(SourceCapability.PROVIDES_CATALOG, SourceCapability.WATCH_STATE_SYNC, SourceCapability.DOWNLOAD) + SERVER_CONVERSIONS,
    )

    override fun addressHealth() = api.health()

    /** Asked at the more preferred addresses first again from time to time, so that coming home is noticed (B-003). */
    override suspend fun availability(): Availability = try {
        api.probe("System/Info/Public")
        Availability.AVAILABLE
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        Availability.UNAVAILABLE
    }

    override fun catalog(): Flow<CatalogEntry> = flow {
        val series = try {
            fetchSeries()
        } catch (e: JellyfinException) {
            throw unavailable(e)
        }
        // A season's own name, overview, and poster, where the server has them; a server that cannot list them
        // still lists its episodes.
        val seasons = try {
            fetchSeasons()
        } catch (e: JellyfinException) {
            if (e.status == 401) throw unavailable(e)
            emptyMap()
        }
        // Every library of the account in turn, so each entry says which library it is in (whether it takes part
        // in the unified library is the library's to decide). The server gives an item that is in two libraries the
        // same ID in both, and it is listed with each. A server with no film or series library is read whole.
        // A library of home videos or music videos holds items of its own kinds, which a library of films lists only as the extras
        // of its films: they are asked for where they belong, and nowhere else (LIB-12).
        val parents: List<Library?> = libraries().ifEmpty { listOf(null) }
        for (library in parents) {
            val parent = library?.section?.id
            val types = if (library?.videos == true) VIDEO_TYPES else "Movie,Episode"
            var start = 0
            while (true) {
                val page = try {
                    api.get(
                        "Items",
                        listOfNotNull(
                            "userId" to credentials.userId,
                            parent?.let { "ParentId" to it },
                            "Recursive" to "true",
                            "IncludeItemTypes" to types,
                            "Fields" to "ProviderIds,MediaSources,DateCreated,PremiereDate,$DESCRIPTION_FIELDS",
                            "EnableUserData" to "true",
                            "SortBy" to "SortName",
                            "StartIndex" to start.toString(),
                            "Limit" to PAGE_SIZE.toString(),
                        ).toMap(),
                    ).obj()
                } catch (e: JellyfinException) {
                    throw unavailable(e)
                } ?: break
                val items = page.array("Items")
                for (item in items) {
                    entry(item, series, seasons)?.let { emit(it.copy(sections = listOfNotNull(parent))) }
                }
                start += items.size
                val total = page.int("TotalRecordCount") ?: start
                if (items.isEmpty() || start >= total) break
            }
        }
    }

    /** The server's box sets (LIB-13), each with what it holds in the server's own order. Read only. */
    override fun collections(): Flow<CatalogCollection> = flow {
        pages(mapOf("Recursive" to "true", "IncludeItemTypes" to "BoxSet", "SortBy" to "SortName")) { boxSet ->
            val id = boxSet.string("Id") ?: return@pages
            val name = boxSet.string("Name")?.takeIf { it.isNotBlank() } ?: return@pages
            val members = mutableListOf<String>()
            pages(mapOf("ParentId" to id)) { child -> child.string("Id")?.let { members += it } }
            val poster = boxSet.obj("ImageTags")?.string("Primary")?.let { mapOf(ArtworkKind.POSTER to "items/$id/images/Primary") }
            emit(CatalogCollection(id, name, members, poster.orEmpty()))
        }
    }

    /** Every item of a listing, a page at a time. */
    private suspend fun pages(query: Map<String, String>, each: suspend (JsonObject) -> Unit) {
        var start = 0
        while (true) {
            val page = api.get("Items", mapOf("userId" to credentials.userId) + query + mapOf("StartIndex" to start.toString(), "Limit" to PAGE_SIZE.toString())).obj() ?: break
            val items = page.array("Items")
            for (item in items) each(item)
            start += items.size
            val total = page.int("TotalRecordCount") ?: start
            if (items.isEmpty() || start >= total) break
        }
    }

    /** A server that answers 401 no longer accepts this device's token: signing in again is the way back. */
    private fun unavailable(e: JellyfinException): SourceUnavailableException =
        if (e.status == 401) SourceSignInRequiredException(descriptor.id, e) else SourceUnavailableException(descriptor.id, e)

    /**
     * The account's libraries that can hold something to watch. Home videos and music videos are mixed ones. Music, books,
     * photos, playlists, and live television are not listed: Reflux would find nothing to play in them.
     */
    override suspend fun sections(): List<SourceSection> = libraries().map { it.section }

    /** A library, and whether it is one of plain videos rather than of films and series. */
    private class Library(val section: SourceSection, val videos: Boolean)

    private suspend fun libraries(): List<Library> {
        val views = try {
            api.get("UserViews", mapOf("userId" to credentials.userId))
        } catch (e: JellyfinException) {
            // Servers before 10.9 only answer the older address.
            if (e.status != 404) throw unavailable(e)
            try {
                api.get("Users/${credentials.userId}/Views")
            } catch (e: JellyfinException) {
                throw unavailable(e)
            }
        }.obj() ?: return emptyList()
        return views.array("Items").mapNotNull { view ->
            val id = view.string("Id") ?: return@mapNotNull null
            val type = view.string("CollectionType")?.lowercase()
            val videos = type == "homevideos" || type == "musicvideos"
            val kind = when (type) {
                "movies" -> SectionKind.MOVIES
                "tvshows" -> SectionKind.SHOWS
                null, "", "mixed", "folders", "homevideos", "musicvideos" -> SectionKind.MIXED
                else -> return@mapNotNull null
            }
            Library(SourceSection(id, view.string("Name") ?: id, kind), videos)
        }
    }

    /** The server streams the file itself (`static`), so what plays is also what a copy is made from. */
    override suspend fun downloadTarget(path: String): PlaybackTarget = playbackTarget(path)

    override suspend fun playbackTarget(path: String): PlaybackTarget {
        val segments = path.split('/')
        val url = when {
            segments.size == 4 && segments[0] == "items" && segments[2] == "sources" -> api.url(
                "Videos/${segments[1]}/stream",
                mapOf("static" to "true", "mediaSourceId" to segments[3]),
            )
            segments.size == 6 && segments[0] == "videos" && segments[3] == "subtitles" ->
                api.url("Videos/${segments[1]}/${segments[2]}/Subtitles/${segments[4]}/${segments[5].replaceFirstChar { it.uppercase() }}")
            // At most as large as Reflux ever shows it, not the original a server keeps: a still or a poster a
            // few hundred kilobytes, so a large library's pictures do not fill the cache (docs/product/METADATA.md).
            segments.size == 4 && segments[0] == "items" && segments[2] == "images" ->
                api.url("Items/${segments[1]}/Images/${segments[3]}", mapOf("maxWidth" to (IMAGE_WIDTHS[segments[3]] ?: 780).toString(), "quality" to "90"))
            else -> throw IllegalArgumentException("not a Jellyfin locator: $path")
        }
        return PlaybackTarget(url, mapOf("Authorization" to api.authorization))
    }

    /**
     * The server's own rule (its "maximum resume percentage", 90% unless an administrator changed it): a
     * progress report or a stop past it marks the item played and clears its position.
     */
    override val marksPlayedPast: Double = 0.90

    /** The server's "minimum resume percentage", 5% unless an administrator changed it: an earlier report's position is not kept. */
    override val keepsPositionsFrom: Double = 0.05

    override suspend fun reportProgress(path: String, positionMs: Long, paused: Boolean) {
        val (itemId, sourceId) = versionIds(path) ?: return
        if (path !in startedSessions.getAndUpdate { it + path }) {
            if (path !in asked) asked[path] = ask(path)
            api.post("Sessions/Playing", playbackBody(path, itemId, sourceId, positionMs, paused))
        } else {
            api.post("Sessions/Playing/Progress", playbackBody(path, itemId, sourceId, positionMs, paused))
        }
    }

    override suspend fun reportStopped(path: String, positionMs: Long) {
        val (itemId, sourceId) = versionIds(path) ?: return
        val open = path in startedSessions.getAndUpdate { it - path }
        val body = playbackBody(path, itemId, sourceId, positionMs, paused = false)
        api.post("Sessions/Playing/Stopped", body)
        // A position brought up to date has nothing to do with a stream being opened for that file.
        if (open) release(path)
        keepEarly(itemId, positionMs)
    }

    /**
     * A stop too early for the server to keep (before its minimum resume percentage: five minutes of a long film) leaves it
     * with no position at all, and another device at the beginning (B2-004). The user's own record is then set as it is, which
     * the server takes for what it is told. Only where the stop left nothing; a server that cannot (before 10.9) is left so.
     */
    private suspend fun keepEarly(itemId: String, positionMs: Long) {
        if (positionMs < MIN_KEPT_MS) return
        try {
            val stored = api.get("Items", mapOf("userId" to credentials.userId, "ids" to itemId, "EnableUserData" to "true")).obj()
                ?.array("Items")?.firstOrNull()?.obj("UserData")?.let(::userState) ?: return
            if (stored.played || stored.positionMs > 0) return
            api.post("UserItems/$itemId/UserData", JsonObject(mapOf("PlaybackPositionTicks" to JsonPrimitive(positionMs * TICKS_PER_MS))), mapOf("userId" to credentials.userId))
        } catch (e: JellyfinException) {
            // The stop itself was told.
        }
    }

    /**
     * With a playback of [path] open, the position goes as that playback's progress: a stop would end its
     * session on the server, and the playback's next report would open another, which the server counts as
     * another play.
     */
    override suspend fun updatePosition(path: String, positionMs: Long) {
        val (itemId, sourceId) = versionIds(path) ?: return
        if (path in startedSessions.value) {
            api.post("Sessions/Playing/Progress", playbackBody(path, itemId, sourceId, positionMs, paused = false))
        } else {
            reportStopped(path, positionMs)
        }
    }

    override suspend fun setPlayed(path: String, played: Boolean) {
        val (itemId, _) = versionIds(path) ?: return
        val params = mapOf("userId" to credentials.userId)
        if (played) api.post("UserPlayedItems/$itemId", null, params) else api.delete("UserPlayedItems/$itemId", params)
    }

    override suspend fun recentUserStates(): List<CopyUserState> = api.get(
        "Items",
        mapOf(
            "userId" to credentials.userId, "Recursive" to "true", "IncludeItemTypes" to "$VIDEO_TYPES", "Fields" to "MediaSources",
            "EnableUserData" to "true", "EnableImages" to "false", "SortBy" to "DatePlayed", "SortOrder" to "Descending",
            "Limit" to RECENT_STATES.toString(), "EnableTotalRecordCount" to "false",
        ),
    ).obj()?.array("Items").orEmpty().mapNotNull { item ->
        val id = item.string("Id") ?: return@mapNotNull null
        // The first file, as the catalog's first version is the one a scan compares.
        val file = item.array("MediaSources").firstNotNullOfOrNull { it.string("Id") } ?: return@mapNotNull null
        val state = item.obj("UserData")?.let(::userState)?.takeIf { it.lastPlayedAtEpochMs != null } ?: return@mapNotNull null
        CopyUserState("items/$id/sources/$file", state).takeUnless { isPlaying(id) }
    }

    override suspend fun userState(path: String): SourceUserState? {
        val (itemId, _) = versionIds(path) ?: return null
        if (isPlaying(itemId)) return null
        return api.get("Items", mapOf("userId" to credentials.userId, "ids" to itemId, "EnableUserData" to "true")).obj()
            ?.array("Items")?.firstOrNull()?.obj("UserData")?.let(::userState)
    }

    /** Whether this device has a playback of [itemId], of any of its files, open. */
    private fun isPlaying(itemId: String): Boolean = startedSessions.value.any { it.startsWith("items/$itemId/") }

    /** Each version's previews as the server last described them; a version without any is remembered as such. */
    private val trickplays = mutableMapOf<String, TrickplayChoice?>()

    private class TrickplayChoice(val manifest: TrickplayManifest, val width: Int)

    /**
     * The server's trickplay tiles for the version at [path] (B-030; Jellyfin 10.9 and later, where the server has
     * generated them: `BaseItemDto.Trickplay`, per media source and width). The width nearest [TRICKPLAY_WIDTH] is
     * used. A server that has none, an older server, or one that cannot be reached now gives none.
     */
    override suspend fun trickplay(path: String): TrickplayManifest? {
        val (itemId, sourceId) = versionIds(path) ?: return null
        if (path in trickplays) return trickplays[path]?.manifest
        val item = try {
            api.get("Items", mapOf("userId" to credentials.userId, "ids" to itemId, "Fields" to "Trickplay")).obj()?.array("Items")?.firstOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return null // not remembered: the server may answer next time
        }
        val choice = item?.obj("Trickplay")?.obj(sourceId)?.let { widths -> chooseTrickplay(itemId, sourceId, widths) }
        trickplays[path] = choice
        return choice?.manifest
    }

    private fun chooseTrickplay(itemId: String, sourceId: String, widths: JsonObject): TrickplayChoice? =
        widths.entries.mapNotNull { (width, info) ->
            val described = info as? JsonObject ?: return@mapNotNull null
            val pixels = width.toIntOrNull() ?: described.int("Width") ?: return@mapNotNull null
            val manifest = TrickplayManifest.of(
                key = "jellyfin/${descriptor.id.value}/$itemId/$sourceId/$pixels",
                intervalMs = described.long("Interval"),
                count = described.int("ThumbnailCount"),
                frameWidth = described.int("Width"),
                frameHeight = described.int("Height"),
                columns = described.int("TileWidth") ?: 1,
                rows = described.int("TileHeight") ?: 1,
            ) ?: return@mapNotNull null
            TrickplayChoice(manifest, pixels)
        }.minByOrNull { kotlin.math.abs(it.width - TRICKPLAY_WIDTH) }

    override suspend fun trickplaySheet(path: String, manifest: TrickplayManifest, sheet: Int): ByteArray? {
        val (itemId, sourceId) = versionIds(path) ?: return null
        val choice = trickplays[path]?.takeIf { it.manifest == manifest } ?: return null
        if (sheet !in 0 until manifest.sheets) return null
        return try {
            api.bytes("Videos/$itemId/Trickplay/${choice.width}/$sheet.jpg", mapOf("MediaSourceId" to sourceId)).takeIf { it.isNotEmpty() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun versionIds(path: String): Pair<String, String>? {
        val segments = path.split('/')
        return if (segments.size == 4 && segments[0] == "items" && segments[2] == "sources") segments[1] to segments[3] else null
    }

    /**
     * What Reflux is really doing, in Jellyfin's words: it opens the file itself ([playbackTarget]), or the stream
     * [negotiate] agreed.
     */
    private fun playbackBody(path: String, itemId: String, mediaSourceId: String, positionMs: Long, paused: Boolean) = JsonObject(
        buildMap {
            put("ItemId", JsonPrimitive(itemId))
            put("MediaSourceId", JsonPrimitive(mediaSourceId))
            put("PositionTicks", JsonPrimitive(positionMs * TICKS_PER_MS))
            put("IsPaused", JsonPrimitive(paused))
            put("PlayMethod", JsonPrimitive(playMethod(asked[path]?.delivery ?: DeliveryMode.DIRECT_PLAY)))
            put("CanSeek", JsonPrimitive(true))
            asked[path]?.answer?.playSessionId?.let { put("PlaySessionId", JsonPrimitive(it)) }
        },
    )

    /**
     * What the server says it would do with [path] for this [request]. Nothing starts on the server until a
     * stream is fetched.
     *
     * @throws JellyfinException when it could not be asked.
     */
    suspend fun playbackInfo(path: String, request: JellyfinPlaybackAsk = JellyfinPlaybackAsk()): JellyfinPlaybackAnswer? {
        val (itemId, sourceId) = requireNotNull(versionIds(path)) { "not a Jellyfin version: $path" }
        val body = JsonObject(
            buildMap<String, JsonElement> {
                put("UserId", JsonPrimitive(credentials.userId))
                put("MediaSourceId", JsonPrimitive(sourceId))
                put("DeviceProfile", Json.parseToJsonElement(request.deviceProfile))
                put("SubtitleStreamIndex", JsonPrimitive(request.subtitleStreamIndex))
                request.audioStreamIndex?.let { put("AudioStreamIndex", JsonPrimitive(it)) }
                put("EnableDirectPlay", JsonPrimitive(request.allowDirectPlay))
                put("EnableDirectStream", JsonPrimitive(request.allowConversion))
                put("EnableTranscoding", JsonPrimitive(request.allowConversion))
                put("AllowVideoStreamCopy", JsonPrimitive(request.copyVideo))
                put("AllowAudioStreamCopy", JsonPrimitive(request.copyAudio))
                put("MaxStreamingBitrate", JsonPrimitive(request.maxBitrate))
                put("AutoOpenLiveStream", JsonPrimitive(false))
            },
        )
        return api.post("Items/$itemId/PlaybackInfo", body).obj()?.let { JellyfinPlaybackAnswer.parse(it, sourceId) }
    }

    /**
     * Carries out [plan] with the server: the plan is decided, and this only says what it needs, with a true account
     * of the client. The answer is kept for reports and evidence. A plan for the original opens the file whatever
     * the server's flags say; if the server disagrees, evidence will show it.
     */
    override suspend fun negotiate(version: MediaVersion, plan: PlannedPlayback, device: DeviceCapabilities): NegotiatedDelivery? {
        val path = version.location.path
        val (itemId, sourceId) = versionIds(path) ?: return null
        val original = plan.delivery == DeliveryMode.DIRECT_PLAY
        val subtitleTrack = plan.subtitleIndex?.takeIf { !plan.subtitleExternal }?.let(version.stream.subtitles::getOrNull)
        val request = JellyfinPlaybackAsk(
            deviceProfile = JellyfinProfile.of(device, plan, version.stream),
            audioStreamIndex = plan.audioIndex?.let(version.stream.audio::getOrNull)?.sourceIndex,
            subtitleStreamIndex = subtitleTrack?.sourceIndex?.takeIf { plan.subtitles == SubtitlePlan.BURN_IN } ?: -1,
            allowConversion = !original,
            allowDirectPlay = original,
            copyVideo = plan.video != VideoPlan.TRANSCODE,
            copyAudio = plan.audio != AudioPlan.CONVERT,
            maxBitrate = JellyfinProfile.bitrateFor(plan, version.stream),
        )
        val answer = ask(path, request, plan.delivery)
        asked[path] = answer
        val subtitle = subtitleTarget(itemId, sourceId, version, plan)
        if (original) return NegotiatedDelivery(playbackTarget(path), subtitle)
        val target = answer.answer?.let(::transcodingTarget) ?: run {
            asked.remove(path)
            return null
        }
        return NegotiatedDelivery(target, subtitle)
    }

    /** The file a plan's subtitle is fetched as: as it is, or in a text format for a conversion. */
    private fun subtitleTarget(itemId: String, sourceId: String, version: MediaVersion, plan: PlannedPlayback): PlaybackTarget? {
        val converted = plan.subtitles == SubtitlePlan.CONVERT
        if (plan.subtitles != SubtitlePlan.EXTERNAL && !converted) return null
        // A sidecar is the client's to open, unless it needs converting.
        if (plan.subtitleExternal && !converted) return null
        val index = plan.subtitleIndex ?: return null
        val track = if (plan.subtitleExternal) null else version.stream.subtitles.getOrNull(index)
        val stream = track?.sourceIndex ?: return null
        val format = if (converted) "vtt" else JellyfinProfile.subtitleExtension(track.format)
        return PlaybackTarget(api.url("Videos/$itemId/$sourceId/Subtitles/$stream/0/Stream.$format"), mapOf("Authorization" to api.authorization))
    }

    override suspend fun release(path: String) {
        startedSessions.update { it - path }
        val done = asked.remove(path) ?: return
        val session = done.answer?.playSessionId ?: return
        if (done.delivery == DeliveryMode.DIRECT_PLAY) return
        try {
            stopConversion(session)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // The server ends an abandoned conversion by itself; this only makes it sooner.
        }
    }

    /** This device's session on the server, or null when the server lists none. */
    suspend fun sessionFacts(): JellyfinSessionFacts? = JellyfinSessionFacts.parse(api.get("Sessions"), credentials.deviceId)

    /** Where [answer]'s conversion is fetched. The URL carries the server's key: it is never logged unredacted. */
    fun transcodingTarget(answer: JellyfinPlaybackAnswer): PlaybackTarget? =
        answer.transcodingUrl?.let(WebAddress::serverPath)?.let { PlaybackTarget(api.url(it), mapOf("Authorization" to api.authorization)) }

    /** Ends a conversion this device started, so that no encode outlives its viewer. */
    suspend fun stopConversion(playSessionId: String) {
        api.delete("Videos/ActiveEncodings", mapOf("deviceId" to credentials.deviceId, "playSessionId" to playSessionId))
    }

    override suspend fun playbackEvidence(path: String): PlaybackEvidence? {
        val (itemId, _) = versionIds(path) ?: return null
        val answer = asked[path] ?: ask(path)
        val session = try {
            withTimeoutOrNull(ASK_WITHIN_MS) { sessionFacts() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        val original = answer.delivery == DeliveryMode.DIRECT_PLAY
        val requested = if (original) "the original file (static stream)" else "a server stream (${answer.delivery})"
        return JellyfinDelivery.evidence(requested, originalRequested = original, itemId, answer.answer, session, answer.authenticated)
    }

    /**
     * Best effort, with a short limit: this only observes, and a server that does not answer must not hold up
     * the report behind it, let alone the playback.
     */
    private suspend fun ask(path: String, request: JellyfinPlaybackAsk = JellyfinPlaybackAsk(), delivery: DeliveryMode = DeliveryMode.DIRECT_PLAY): Asked = try {
        withTimeoutOrNull(ASK_WITHIN_MS) {
            val answer = playbackInfo(path, request)
            Asked(answer, authenticated = answer != null, delivery)
        } ?: Asked(null, null, delivery)
    } catch (e: CancellationException) {
        throw e
    } catch (e: JellyfinException) {
        Asked(null, if (e.status == 401 || e.status == 403) false else null, delivery)
    } catch (_: Exception) {
        Asked(null, null, delivery)
    }

    private fun playMethod(delivery: DeliveryMode): String = when (delivery) {
        DeliveryMode.REMUX -> "DirectStream"
        DeliveryMode.AUDIO_CONVERSION, DeliveryMode.VIDEO_TRANSCODE -> "Transcode"
        else -> "DirectPlay"
    }

    private class Series(
        val name: String,
        val year: Int?,
        val providerIds: Map<String, String>,
        val artwork: Map<ArtworkKind, String>,
        val description: Description?,
    )

    private suspend fun fetchSeries(): Map<String, Series> {
        val response = api.get(
            "Items",
            mapOf(
                "userId" to credentials.userId,
                "Recursive" to "true",
                "IncludeItemTypes" to "Series",
                "Fields" to "ProviderIds,PremiereDate,$DESCRIPTION_FIELDS",
            ),
        ).obj() ?: return emptyMap()
        return response.array("Items").mapNotNull { item ->
            val id = item.string("Id") ?: return@mapNotNull null
            val (title, year) = titleAndYear(item.string("Name") ?: return@mapNotNull null, item.int("ProductionYear"))
            id to Series(title, year, providerIds(item), artwork(item, episode = false), description(item, title, kind = DescribedKind.SHOW))
        }.toMap()
    }

    private suspend fun fetchSeasons(): Map<String, CatalogSeason> {
        val response = api.get(
            "Items",
            mapOf("userId" to credentials.userId, "Recursive" to "true", "IncludeItemTypes" to "Season", "Fields" to "Overview,PremiereDate"),
        ).obj() ?: return emptyMap()
        return response.array("Items").mapNotNull { item ->
            val id = item.string("Id") ?: return@mapNotNull null
            val poster = if (item.obj("ImageTags")?.string("Primary") != null) mapOf(ArtworkKind.POSTER to "items/$id/images/Primary") else emptyMap()
            id to CatalogSeason(
                title = item.string("Name")?.takeIf { it.isNotBlank() },
                overview = item.string("Overview")?.takeIf { it.isNotBlank() },
                airDate = dateOf(item.string("PremiereDate")),
                artwork = poster,
            )
        }.toMap()
    }

    private enum class DescribedKind { MOVIE, SHOW, EPISODE }

    /**
     * What the server says an item is about, in Reflux's terms. Not its people: a server takes about twenty
     * milliseconds an item to list them (measured on a real library: a whole scan went from 3 to 25 seconds), and a
     * scan runs at every start. Cast comes from the metadata provider (docs/product/METADATA.md).
     */
    private fun description(item: JsonObject, title: String?, kind: DescribedKind): Description? {
        return Description(
            title = title,
            originalTitle = item.string("OriginalTitle")?.takeIf { it.isNotBlank() && it != title },
            overview = item.string("Overview")?.takeIf { it.isNotBlank() },
            tagline = item.strings("Taglines").firstOrNull { it.isNotBlank() },
            genres = item.strings("Genres").filter { it.isNotBlank() },
            runtimeMinutes = item.long("RunTimeTicks")?.div(TICKS_PER_MS * 60_000)?.toInt()?.takeIf { it > 0 },
            releaseDate = dateOf(item.string("PremiereDate")),
            endDate = if (kind == DescribedKind.SHOW) dateOf(item.string("EndDate")) else null,
            rating = item.double("CommunityRating")?.takeIf { it > 0 },
            contentRating = item.string("OfficialRating")?.takeIf { it.isNotBlank() },
            studios = item.array("Studios").mapNotNull { it.string("Name")?.takeIf(String::isNotBlank) }.take(2),
        ).takeUnless { it.empty }
    }

    private fun entry(item: JsonObject, series: Map<String, Series>, seasons: Map<String, CatalogSeason> = emptyMap()): CatalogEntry? {
        val id = item.string("Id") ?: return null
        val versions = item.array("MediaSources").mapNotNull { version(id, item, it) }
        if (versions.isEmpty()) return null
        val identity = when (item.string("Type")) {
            "Movie", "Video", "MusicVideo" -> {
                val (title, year) = titleAndYear(item.string("Name") ?: return null, item.int("ProductionYear") ?: dateOf(item.string("PremiereDate"))?.year)
                ParsedMedia(kind = ParsedKind.MOVIE, title = title, year = year, externalIds = providerIds(item))
            }
            "Episode" -> {
                val show = item.string("SeriesId")?.let(series::get)
                ParsedMedia(
                    kind = ParsedKind.EPISODE,
                    title = show?.name ?: item.string("SeriesName") ?: return null,
                    year = show?.year,
                    season = item.int("ParentIndexNumber") ?: 1,
                    episode = item.int("IndexNumber"),
                    episodeEnd = item.int("IndexNumberEnd"),
                    airDate = dateOf(item.string("PremiereDate")).takeIf { item.int("IndexNumber") == null },
                    episodeTitle = item.string("Name"),
                    externalIds = show?.providerIds.orEmpty(),
                )
            }
            else -> return null
        }
        val show = item.string("SeriesId")?.let(series::get)
        val episode = identity.kind == ParsedKind.EPISODE
        return CatalogEntry(
            identity = identity,
            versions = versions,
            artwork = artwork(item, episode = episode),
            showArtwork = show?.artwork.orEmpty(),
            userState = item.obj("UserData")?.let(::userState),
            description = description(item, if (episode) identity.episodeTitle else identity.title, if (episode) DescribedKind.EPISODE else DescribedKind.MOVIE),
            showDescription = show?.description,
            season = item.string("SeasonId")?.let(seasons::get),
            collectionKeys = listOfNotNull(item.string("Id"), item.string("SeriesId")),
            addedAtEpochMs = instantOf(item.string("DateCreated")),
        )
    }

    private fun version(itemId: String, item: JsonObject, source: JsonObject): CatalogVersion? {
        val sourceId = source.string("Id") ?: return null
        val streams = source.array("MediaStreams")
        val video = streams.firstOrNull { it.string("Type") == "Video" }?.let(::videoStream)
        val audio = streams.filter { it.string("Type") == "Audio" }.map(::audioStream)
        val embeddedSubtitles = streams.filter { it.string("Type") == "Subtitle" && !it.bool("IsExternal") }.map {
            SubtitleStream(subtitleFormat(it.string("Codec")), it.string("Language"), it.bool("IsForced"), it.bool("IsDefault"), it.bool("IsHearingImpaired"), it.int("Index"))
        }
        val externalSubtitles = streams.filter { it.string("Type") == "Subtitle" && it.bool("IsExternal") }.mapNotNull {
            val index = it.int("Index") ?: return@mapNotNull null
            val format = subtitleFormat(it.string("Codec"))
            val extension = when (format) {
                SubtitleFormat.ASS -> "ass"
                SubtitleFormat.WEBVTT -> "vtt"
                SubtitleFormat.PGS -> "sup"
                else -> "srt"
            }
            CatalogSubtitle(
                path = "videos/$itemId/$sourceId/subtitles/$index/stream.$extension",
                format = format,
                language = it.string("Language"),
                forced = it.bool("IsForced"),
                hearingImpaired = it.bool("IsHearingImpaired"),
            )
        }
        val sources = item.array("MediaSources").size
        return CatalogVersion(
            path = "items/$itemId/sources/$sourceId",
            sizeBytes = source.long("Size") ?: 0,
            modifiedAtEpochMs = instantOf(item.string("DateCreated")) ?: 0,
            stream = StreamInfo(
                container = containerOf(source.string("Container")),
                video = video,
                audio = audio,
                subtitles = embeddedSubtitles,
                durationMs = (source.long("RunTimeTicks") ?: item.long("RunTimeTicks"))?.div(TICKS_PER_MS),
                bitrateBps = source.long("Bitrate"),
            ),
            // Jellyfin names multiple versions of one item after their files ("Heat 4K", "2160p HDR", "Director's Cut"):
            // only a cut or an edition is kept; the stream says what its resolution and range are (B-024).
            edition = source.string("Name")?.takeIf { sources > 1 }?.let { dev.reflux.core.identify.VersionNames.edition(it, item.string("Name")) },
            subtitles = externalSubtitles,
        )
    }

    private fun videoStream(json: JsonObject) = VideoStream(
        codec = when (json.string("Codec")?.lowercase()) {
            "h264", "avc" -> VideoCodec.H264
            "hevc", "h265" -> VideoCodec.HEVC
            "av1" -> VideoCodec.AV1
            "vp9" -> VideoCodec.VP9
            "vp8" -> VideoCodec.VP8
            "mpeg2video" -> VideoCodec.MPEG2
            "mpeg4", "msmpeg4v3" -> VideoCodec.MPEG4_PART2
            "vc1" -> VideoCodec.VC1
            else -> VideoCodec.UNKNOWN
        },
        width = json.int("Width"),
        height = json.int("Height"),
        bitDepth = json.int("BitDepth"),
        dynamicRange = when (json.string("VideoRangeType")?.uppercase()) {
            "DOVI", "DOVIWITHHDR10", "DOVIWITHHLG", "DOVIWITHSDR", "DOVIWITHHDR10PLUS" -> DynamicRange.DOLBY_VISION
            "HDR10PLUS" -> DynamicRange.HDR10_PLUS
            "HDR10" -> DynamicRange.HDR10
            "HLG" -> DynamicRange.HLG
            else -> if (json.string("VideoRange") == "HDR") DynamicRange.HDR10 else DynamicRange.SDR
        },
        dolbyVisionProfile = json.int("DvProfile"),
        frameRate = json.double("RealFrameRate"),
        profile = VideoProfile.fromName(json.string("Profile")),
        level = json.int("Level")?.takeIf { it >= 0 },
    )

    /** A server may name every format a demuxer takes (`mov,mp4,m4a,3gp`): the first one known is not the point, MP4 is. */
    private fun containerOf(names: String?): Container {
        val known = names.orEmpty().split(',').map { Container.fromExtension(it.trim()) }.filter { it != Container.UNKNOWN }
        return if (Container.MP4 in known) Container.MP4 else known.firstOrNull() ?: Container.UNKNOWN
    }

    private fun audioStream(json: JsonObject): AudioStream {
        val profile = json.string("Profile").orEmpty().lowercase()
        val title = (json.string("DisplayTitle") ?: json.string("Title")).orEmpty().lowercase()
        return AudioStream(
            codec = when (json.string("Codec")?.lowercase()) {
                "aac" -> AudioCodec.AAC
                "mp3" -> AudioCodec.MP3
                "ac3" -> AudioCodec.AC3
                "eac3" -> AudioCodec.EAC3
                "dts" -> if ("ma" in profile || "dts:x" in profile || "x" == profile) AudioCodec.DTS_HD_MA else AudioCodec.DTS
                "truehd" -> AudioCodec.TRUEHD
                "flac" -> AudioCodec.FLAC
                "alac" -> AudioCodec.ALAC
                "opus" -> AudioCodec.OPUS
                "vorbis" -> AudioCodec.VORBIS
                null -> AudioCodec.UNKNOWN
                else -> if (json.string("Codec")!!.startsWith("pcm")) AudioCodec.PCM else AudioCodec.UNKNOWN
            },
            channels = json.int("Channels"),
            language = json.string("Language"),
            atmos = "atmos" in profile || "atmos" in title,
            default = json.bool("IsDefault"),
            sampleRate = json.int("SampleRate"),
            sourceIndex = json.int("Index"),
        )
    }

    private fun subtitleFormat(codec: String?) = when (codec?.lowercase()) {
        "subrip", "srt" -> SubtitleFormat.SRT
        "ass", "ssa" -> SubtitleFormat.ASS
        "webvtt", "vtt" -> SubtitleFormat.WEBVTT
        "pgssub", "pgs", "hdmv_pgs_subtitle" -> SubtitleFormat.PGS
        "dvdsub", "vobsub", "dvd_subtitle" -> SubtitleFormat.VOBSUB
        "dvbsub" -> SubtitleFormat.DVB
        "ttml" -> SubtitleFormat.TTML
        else -> SubtitleFormat.UNKNOWN
    }

    private fun providerIds(item: JsonObject): Map<String, String> {
        val ids = item.obj("ProviderIds") ?: return emptyMap()
        return buildMap {
            ids.string("Tmdb")?.takeIf { it.isNotBlank() }?.let { put("tmdb", it) }
            ids.string("Imdb")?.takeIf { it.isNotBlank() }?.let { put("imdb", it) }
            ids.string("Tvdb")?.takeIf { it.isNotBlank() }?.let { put("tvdb", it) }
        }
    }

    private fun artwork(item: JsonObject, episode: Boolean): Map<ArtworkKind, String> {
        val id = item.string("Id") ?: return emptyMap()
        val tags = item.obj("ImageTags")
        return buildMap {
            if (tags?.string("Primary") != null) put(if (episode) ArtworkKind.THUMBNAIL else ArtworkKind.POSTER, "items/$id/images/Primary")
            if (tags?.string("Logo") != null) put(ArtworkKind.LOGO, "items/$id/images/Logo")
            if ((item["BackdropImageTags"] as? JsonArray)?.isNotEmpty() == true) {
                put(ArtworkKind.BACKDROP, "items/$id/images/Backdrop")
            }
        }
    }

    private fun userState(data: JsonObject) = SourceUserState(
        played = data.bool("Played"),
        positionMs = (data.long("PlaybackPositionTicks") ?: 0) / TICKS_PER_MS,
        playCount = data.int("PlayCount") ?: 0,
        lastPlayedAtEpochMs = instantOf(data.string("LastPlayedDate")),
        favorite = data.bool("IsFavorite"),
    )

    companion object {
        const val TYPE: String = "jellyfin"

        /** How many of the works watched last are asked about: more than anyone watches between two askings. */
        private const val RECENT_STATES = 30

        /** The earliest place worth continuing from, as Reflux's own (`WatchRules.MIN_RESUME_MS`). */
        private const val MIN_KEPT_MS = 60_000L

        /** What a Jellyfin server can do, each seen live (docs/product/PLAYBACK.md, section 3). Reflux does not ask for any of it yet. */
        private val SERVER_CONVERSIONS = setOf(
            SourceCapability.SERVER_REMUX, SourceCapability.SERVER_AUDIO_CONVERSION, SourceCapability.SERVER_TRANSCODE,
            SourceCapability.SERVER_SUBTITLE_EXTRACTION, SourceCapability.SERVER_SUBTITLE_CONVERSION, SourceCapability.SERVER_BURN_IN,
        )
        /** Every kind of item Reflux plays, home videos and music videos among them. */
private const val VIDEO_TYPES = "Movie,Episode,Video,MusicVideo"

private const val PAGE_SIZE = 500

        /** The widest each kind of picture is asked for: a backdrop fills a large screen; the rest are smaller. */
        private val IMAGE_WIDTHS = mapOf("Backdrop" to 1920, "Logo" to 800, "Primary" to 780)

        /** The preview width asked for when a server keeps several (its default is 320): enough for a floating preview. */
        private const val TRICKPLAY_WIDTH = 320

        /** What a description is made of, asked for with the catalog (and the series): fields that cost a server nothing measurable. */
        private const val DESCRIPTION_FIELDS = "Overview,Genres,Taglines,Studios,OriginalTitle"
        private const val TICKS_PER_MS = 10_000L
        private const val ASK_WITHIN_MS = 3_000L

        /**
         * Signs in and returns credentials to persist. Never stores the password.
         *
         * @throws JellyfinException when the server is unreachable or rejects the login.
         */
        suspend fun connect(
            serverUrl: String,
            username: String,
            password: String,
            http: HttpFetcher,
            deviceId: String,
            deviceName: String = "Reflux",
        ): JellyfinCredentials = signIn(serverUrl, username, password, http, deviceId, deviceName).first

        /** Signs in, and also says what the server calls itself. */
        internal suspend fun signIn(
            serverUrl: String,
            username: String,
            password: String,
            http: HttpFetcher,
            deviceId: String,
            deviceName: String,
        ): Pair<JellyfinCredentials, String?> {
            val url = normalizeUrl(serverUrl)
            val api = JellyfinApi(url, http, deviceId, deviceName)
            val info = api.get("System/Info/Public").obj() ?: throw JellyfinException("not a Jellyfin server")
            if (info.string("Id") == null && info.string("Version") == null) throw JellyfinException("not a Jellyfin server")
            val body = JsonObject(mapOf("Username" to JsonPrimitive(username), "Pw" to JsonPrimitive(password)))
            val auth = api.post("Users/AuthenticateByName", body).obj() ?: throw JellyfinException("empty login response")
            val credentials = JellyfinCredentials(
                serverUrl = url,
                serverId = auth.string("ServerId") ?: info.string("Id") ?: throw JellyfinException("missing server id"),
                userId = auth.obj("User")?.string("Id") ?: throw JellyfinException("missing user id"),
                accessToken = auth.string("AccessToken") ?: throw JellyfinException("missing access token"),
                deviceId = deviceId,
                userName = auth.obj("User")?.string("Name") ?: username,
            )
            return credentials to info.string("ServerName")?.takeIf { it.isNotBlank() }
        }

        /**
         * Ends the session [credentials] signed in to: `POST Sessions/Logout`, sent with the access token
         * itself, revokes that token and no other (the server looks up the one device record holding it). Not
         * the account's other sessions, other devices, or other clients; no administrator rights are needed.
         *
         * A 401 means the server no longer accepts the token (it was already ended, or expired), which is the
         * point. Anything else but the server's empty success is not taken as ended.
         *
         * @throws JellyfinException when the server could not be reached or the end not confirmed.
         */
        internal suspend fun signOut(credentials: JellyfinCredentials, http: HttpFetcher, deviceName: String) {
            val api = JellyfinApi(dev.reflux.core.net.EndpointSelector(credentials.addresses, monotonicMs), http, credentials.deviceId, deviceName, credentials.accessToken)
            try {
                api.postWithoutAnswer("Sessions/Logout")
            } catch (e: JellyfinException) {
                if (e.status != 401) throw e
            }
        }

        private val trailingYear =Regex("""^(.*\S)\s*\(((?:18|19|20)\d{2})\)$""")

        /**
         * A title as a work is known by, and its year. A server names an item it found no metadata for after
         * its folder, year and all ("Night Drive (2021)"); that year is not part of the title, and with it
         * left in, the server's copy would not be recognized as the work a local file of the same film is.
         * A year in the name that contradicts the one the server reports is left alone.
         */
        internal fun titleAndYear(name: String, year: Int?): Pair<String, Int?> {
            val match = trailingYear.matchEntire(name.trim()) ?: return name to year
            val named = match.groupValues[2].toInt()
            return if (year == null || year == named) match.groupValues[1] to named else name to year
        }

        /** Accepts `host`, `host:8096`, or full URLs; defaults to http. */
        fun normalizeUrl(input: String): String {
            val trimmed = input.trim().trimEnd('/')
            return if ("://" in trimmed) trimmed else "http://$trimmed"
        }

        /** Private addresses and single-label or `.local` hosts are on the local network. */
        fun localityOf(serverUrl: String): SourceLocality {
            val host = serverUrl.substringAfter("://").substringBefore('/').substringBeforeLast(':').removePrefix("[").removeSuffix("]").lowercase()
            val octets = host.split('.').mapNotNull { it.toIntOrNull() }
            val privateIp = octets.size == 4 && (
                octets[0] == 10 || octets[0] == 127 || (octets[0] == 192 && octets[1] == 168) ||
                    (octets[0] == 172 && octets[1] in 16..31) || (octets[0] == 100 && octets[1] in 64..127)
                )
            val localName = host == "localhost" || '.' !in host || host.endsWith(".local") || host.endsWith(".lan") ||
                host.endsWith(".home") || host.endsWith(".internal") || host == "::1" || host.startsWith("fd") || host.startsWith("fe80")
            return if (privateIp || localName) SourceLocality.LOCAL_NETWORK else SourceLocality.REMOTE
        }

        internal fun dateOf(value: String?): CalendarDate? = value?.take(10)?.let(CalendarDate::parse)

        /** Parses ISO-8601 timestamps as Jellyfin writes them (`2024-03-14T12:34:56.1234567Z`). */
        internal fun instantOf(value: String?): Long? {
            val match = Regex("""^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2}):(\d{2})(?:\.(\d+))?(Z|[+-]\d{2}:?\d{2})?$""")
                .matchEntire(value ?: return null) ?: return null
            val g = match.groupValues
            val days = daysFromCivil(g[1].toInt(), g[2].toInt(), g[3].toInt())
            val millis = g[7].padEnd(3, '0').take(3).ifEmpty { "0" }.toLong()
            var epoch = ((days * 24 + g[4].toLong()) * 60 + g[5].toLong()) * 60_000 + g[6].toLong() * 1000 + millis
            val zone = g[8]
            if (zone.isNotEmpty() && zone != "Z") {
                val sign = if (zone[0] == '-') -1 else 1
                val digits = zone.drop(1).replace(":", "")
                epoch -= sign * (digits.take(2).toLong() * 60 + digits.drop(2).toLong()) * 60_000
            }
            return epoch
        }

        private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
            val y = (if (month <= 2) year - 1 else year).toLong()
            val era = (if (y >= 0) y else y - 399) / 400
            val yearOfEra = y - era * 400
            val dayOfYear = (153 * (if (month > 2) month - 3 else month + 9) + 2) / 5 + day - 1
            val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
            return era * 146_097 + dayOfEra - 719_468
        }
    }
}
