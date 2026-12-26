package dev.reflux.desktop.engine

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDirectoriesTest {
    private fun data(vararg env: Pair<String, String>) = AppDirectories.data(mapOf(*env), "Linux", "/home/anna")

    /** Set but empty counts as not set. Read as a path, it put the library wherever Reflux was started from. */
    @Test
    fun anEmptyDataHomeIsNone() {
        assertEquals(Path.of("/home/anna/.local/share/reflux"), data())
        assertEquals(Path.of("/home/anna/.local/share/reflux"), data("XDG_DATA_HOME" to ""))
        assertEquals(Path.of("/data/reflux"), data("XDG_DATA_HOME" to "/data"))
    }
}
