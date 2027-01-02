package dev.reflux.desktop

import dev.reflux.core.update.TrustedKeys
import java.net.URI
import java.util.Base64
import java.util.Properties

/**
 * A package made to try updates with, before anything is published (docs/release/UPDATES.md, "Trying an update"): it believes a
 * key made for the trial, and asks a server on this computer or its host. It is there only when the build was given `-Preflux.updateTrial`, which
 * a build on GitHub refuses; no released Reflux has the file this reads.
 */
internal class UpdateTrial(val from: String, val keys: TrustedKeys) {
    /** The files are where the information is, whatever secure address it names. */
    fun route(url: String): URI = URI(from.trimEnd('/') + "/" + url.substringAfterLast('/'))

    companion object {
        fun read(): UpdateTrial? {
            val said = UpdateTrial::class.java.getResourceAsStream("/dev/reflux/desktop/update-trial.properties")?.use { Properties().apply { load(it) } } ?: return null
            return UpdateTrial(said.getProperty("from"), TrustedKeys(listOf(Base64.getDecoder().decode(said.getProperty("key")))))
        }
    }
}
