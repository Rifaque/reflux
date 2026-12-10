package dev.reflux.desktop

import javax.swing.JPanel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * B-084: the Linux integrated picture's choices that need no window. Which decoding it asks for by the OpenGL Skiko draws with
 * (measured 2026-11-24, CACHY-011), the engine's options (no window of its own), and that a component without Skiko's OpenGL
 * layer is never taken for one: the picture is then not drawn in the scene and the reason is given, so the log never
 * mistakes the fallback for the integrated picture.
 */
class LinuxGlVideoTest {
    /**
     * B-166: a frame libmpv announced is drawn even when libmpv no longer reports it (it let it go unrendered after waiting), so
     * a seek while paused never leaves the picture on the frame before it; a draw with nothing announced renders nothing.
     */
    @Test
    fun aFrameAnnouncedIsDrawnEvenAfterLibmpvLetItGo() {
        val frame = dev.reflux.playback.mpv.MpvGlRender.UPDATE_FRAME
        assertTrue(LinuxGlVideo.shouldRender(frame, fresh = false, announced = true))
        assertTrue(LinuxGlVideo.shouldRender(0L, fresh = false, announced = true), "announced, then let go by libmpv")
        assertTrue(LinuxGlVideo.shouldRender(frame, fresh = false, announced = false))
        assertTrue(LinuxGlVideo.shouldRender(0L, fresh = true, announced = false), "a new texture")
        assertFalse(LinuxGlVideo.shouldRender(0L, fresh = false, announced = false), "nothing new: the texture is drawn as it is")
    }

    @Test
    fun onMesaTheFrameIsDecodedByTheGpuThatDrawsIt() {
        val intel = "GraphicsApi: OPENGL\nOS: linux x64\nVendor: Intel\nModel: Mesa Intel(R) Graphics (ARL)"
        assertEquals("vaapi-copy,auto-copy-safe", DesktopPlatform.renderedHwdec(intel))
        assertEquals("vaapi-copy,auto-copy-safe", DesktopPlatform.renderedHwdec("Vendor: AMD\nModel: AMD Radeon Graphics (radeonsi)"))
        assertEquals("vaapi-copy,auto-copy-safe", DesktopPlatform.renderedHwdec(null), "unknown: never a second GPU first")
    }

    @Test
    fun onNvidiasOpenGLDecodingNeedsNoCopy() {
        assertEquals("auto-safe", DesktopPlatform.renderedHwdec("Vendor: NVIDIA Corporation\nModel: NVIDIA GeForce RTX 5060 Laptop GPU/PCIe/SSE2"))
    }

    /** B-104: decoding on the GPU that draws, whichever render node it has. */
    @Test
    fun decodingIsOnTheNodeOfTheGpuThatDraws() {
        val drm = java.nio.file.Files.createTempDirectory("reflux-drm").toFile()
        fun node(name: String, vendor: String) = drm.resolve("$name/device").apply { mkdirs() }.resolve("vendor").writeText("$vendor\n")
        val intel = "GraphicsApi: OPENGL\nOS: linux x64\nVendor: Intel\nModel: Mesa Intel(R) Graphics (ARL)"
        val amd = "GraphicsApi: OPENGL\nVendor: AMD\nModel: AMD Radeon Graphics (radeonsi)"
        try {
            assertNull(DesktopPlatform.drawingNode(intel, drm), "no nodes")
            assertNull(DesktopPlatform.drawingNode(intel, drm.resolve("absent")))
            // The owner's Ubuntu laptop: NVIDIA has the first node.
            node("renderD128", "0x10de")
            node("renderD129", "0x8086")
            drm.resolve("card1/device").mkdirs()
            assertEquals("/dev/dri/renderD129", DesktopPlatform.drawingNode(intel, drm))
            assertNull(DesktopPlatform.drawingNode(amd, drm), "a GPU that is not there")
            assertNull(DesktopPlatform.drawingNode("Vendor: NVIDIA Corporation\nModel: NVIDIA GeForce", drm), "no VA-API")
            assertNull(DesktopPlatform.drawingNode(null, drm))
            assertEquals("/dev/dri/renderD129", DesktopPlatform.drawingNode("Vendor: Mesa\nModel: Mesa Intel(R) UHD Graphics", drm))
            // Two of one vendor: which of them draws is not known, so libmpv chooses as before.
            node("renderD130", "0x8086")
            assertNull(DesktopPlatform.drawingNode(intel, drm))
        } finally {
            drm.deleteRecursively()
        }
    }

    @Test
    fun theEngineHasNoWindowOfItsOwn() {
        val options = DesktopPlatform.RENDERED_OPTIONS
        assertEquals("libmpv", options["vo"])
        assertFalse("wid" in options, "no window handed to the engine")
        assertFalse("hwdec" in options, "decoding is chosen per OpenGL, when the engine is made")
    }

    /** B-159: frames reach libmpv's textures through a pixel buffer, not written into them directly (dashes on Intel, Mesa). */
    @Test
    fun framesAreUploadedThroughAPixelBuffer() {
        assertEquals("yes", DesktopPlatform.RENDERED_OPTIONS["opengl-pbo"])
        assertFalse("opengl-pbo" in DesktopPlatform.embeddedOptions(1L, linux = true, guarded = true), "mpv's own window is unchanged")
    }

    @Test
    fun aComponentWithoutSkikosOpenGLIsNotTakenForIt() {
        val panel = JPanel()
        assertNull(SkikoGl.layer(panel))
        assertNull(SkikoGl.directContext(panel))
        assertNull(SkikoGl.renderInfo(panel))
        assertFalse(SkikoGl.renderImmediately(panel))
        val video = LinuxGlVideo(panel)
        assertFalse(video.available)
        assertTrue("Skia layer" in video.unavailableReason() || "libGL" in video.unavailableReason(), video.unavailableReason())
    }

    @Test
    fun theLogNamesEachRendererApart() {
        assertNotEquals(LinuxGlVideo.RENDERER, LinuxGlVideo.FALLBACK)
        assertEquals("linux-mpv-gl-integrated", LinuxGlVideo.RENDERER)
        assertEquals("linux-x11-shape-fallback", LinuxGlVideo.FALLBACK)
        assertEquals(SkikoGl.TESTED_VERSION, SkikoGl.version, "Skiko changed: the reflection in SkikoGl must be verified again")
    }
}
