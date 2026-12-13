package dev.reflux.ui

import dev.reflux.core.model.ProfileId
import dev.reflux.library.PipelineActivity
import kotlin.test.Test
import kotlin.test.assertEquals

/** PROF-09: the library's sign is on every page, and names another profile's account to nobody else. */
class ActivityLabelTest {
    private val alex = ProfileId("alex")
    private val sam = ProfileId("sam")

    @Test
    fun anAccountIsNamedOnlyToItsOwnProfile() {
        val scanning = PipelineActivity.Scanning("Alex's server", owner = alex)
        assertEquals("Scanning Alex's server", activityLabel(scanning, alex))
        assertEquals("Updating the library", activityLabel(scanning, sam))
        assertEquals("Updating the library", activityLabel(scanning, null), "before a profile is open, nobody is told")
    }

    @Test
    fun aSharedSourceIsNamedToEveryone() =
        assertEquals("Scanning Films", activityLabel(PipelineActivity.Scanning("Films"), sam))
}
