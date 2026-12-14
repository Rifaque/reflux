package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ZzDebugTest {
    @Test
    fun tree() {
        val world = TestWorld(metadata = false).also {
            for (season in 1..20) for (episode in 1..(if (season == 1) 30 else 2)) it.file("Long Show/Season $season/Long.Show.S%02dE%02d.mkv".format(season, episode)); it.file("Long Show/Season 0/Long.Show.S00E01.mkv")
            runBlocking { it.pipeline.refresh() }
        }
        screen(world, FakePlatform(), 1440, 900) { app ->
            runOnIdle { app.navigator.open(Destination.Details(world.library.shows().single().item.id, season = 18)) }
            await("tabs") { onRoot().printToString(3000).contains("Season 2") }
            java.io.File("C:/Users/rifaq/AppData/Local/Temp/claude/s/614578677986/scratchpad/zz-tree.txt").writeText(onRoot().printToString(100000))
        }
    }
}
