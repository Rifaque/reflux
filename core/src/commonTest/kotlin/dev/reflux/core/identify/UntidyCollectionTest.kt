package dev.reflux.core.identify

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The labelled collection (LIB-12): folders as people keep them, each file with what it is and what Reflux takes it for. A rule of
 * [MediaPathParser] changes only against it: where [Case.now] differs from [Case.right] Reflux is wrong today and says so here,
 * and a change that moves any line shows it, before and after, in the failure.
 */
class UntidyCollectionTest {
    private data class Case(val path: String, val right: String, val now: String = right)

    private val parser = MediaPathParser(maxYear = 2026)

    private fun said(path: String): String {
        val parsed = parser.parse(path) ?: return "nothing"
        val what = when (parsed.kind) {
            ParsedKind.MOVIE -> "film ${parsed.title}" + (parsed.year?.let { " ($it)" } ?: "")
            ParsedKind.EPISODE -> "episode ${parsed.title} " + (parsed.airDate?.let { "${it.year}-${it.month}-${it.day}" } ?: "${parsed.season ?: "?"}x${parsed.episode ?: parsed.absoluteEpisode ?: "?"}")
            else -> return parsed.kind.name.lowercase()
        }
        return what + if (parsed.confidence.level == ConfidenceLevel.LOW) ", unsure" else ""
    }

    private val collection = listOf(
        // Everything in one folder.
        Case("Stuff/Heat.1995.1080p.mkv", "film Heat (1995)"),
        Case("Stuff/Lost.S01E02.mkv", "episode Lost 1x2"),
        Case("Stuff/lost 1x03.avi", "episode Lost 1x3"),
        Case("Stuff/VID_20190804_142233.mp4", "film Vid 20190804 142233, unsure"),
        Case("Stuff/IMG_0042.MOV", "film Img 0042, unsure"),
        Case("Stuff/movie.mkv", "film Movie, unsure", now = "film Stuff"),
        Case("Stuff/00001.mkv", "film 00001, unsure", now = "film Stuff"),
        Case("Stuff/New folder/video.mp4", "film Video, unsure", now = "film New folder"),
        // Seasons beside films.
        Case("Films/Dune (2021).mkv", "film Dune (2021)"),
        Case("Films/Severance/Season 1/01 - Good News About Hell.mkv", "episode Severance 1x1"),
        Case("Films/Severance/Season 1/Episode 2.mkv", "episode Severance 1x2"),
        Case("Films/Severance/S02/Severance.S02E01.mkv", "episode Severance 2x1"),
        Case("Films/The Wire/Season 3/S03E04.mkv", "episode The Wire 3x4"),
        Case("Films/Planet Earth/Planet Earth - 1x05 - Deserts.mkv", "episode Planet Earth 1x5"),
        // Names that mislead.
        Case("Films/1917.mkv", "film 1917", now = "film 1917, unsure"),
        Case("Films/Apollo 13 (1995).mkv", "film Apollo 13 (1995)"),
        Case("Films/Ocean's 8 (2018)/oceans8.mkv", "film Ocean's 8 (2018)", now = "film Oceans8"),
        Case("Films/Kill Bill Vol. 2 (2004).mkv", "film Kill Bill Vol. 2 (2004)"),
        Case("Films/www.site.com - Arrival (2016).mkv", "film Arrival (2016)", now = "film www.site.com - Arrival (2016)"),
        Case("Downloads/[Group] Frieren - 07 [1080p].mkv", "episode Frieren 1x7"),
        Case("Downloads/The.Daily.Show.2024.03.14.mkv", "episode The Daily Show 2024-3-14"),
        // Not films of their own.
        Case("Films/Heat (1995)/Heat-trailer.mkv", "extra"),
        Case("Films/Heat (1995)/Featurettes/Making of.mkv", "extra"),
        Case("Films/Heat.1995/sample.mkv", "sample"),
        Case("Films/Alien (1979)/BDMV/STREAM/00012.m2ts", "disc_structure"),
        Case("Films/Alien (1979)/VIDEO_TS/VTS_01_1.VOB", "disc_structure"),
        Case("Films/Heat (1995)/poster.jpg", "nothing"),
    )

    @Test
    fun everyFileIsTakenForWhatIsWrittenHere() {
        val moved = collection.filter { said(it.path) != it.now }
        assertEquals(emptyList(), moved.map { "${it.path}: was ${it.now}, is ${said(it.path)}, should be ${it.right}" })
    }

    @Test
    fun noFileIsLeftOutWithoutAReason() {
        // What is not a film, an episode or one of the kinds left out and counted is not a video.
        val silent = collection.filter { parser.parse(it.path) == null }.map { it.path }
        assertEquals(listOf("Films/Heat (1995)/poster.jpg"), silent)
    }
}
