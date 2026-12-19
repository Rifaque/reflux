package dev.reflux.sources.smb

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** SEC-04: a share address pasted into the form is hostile until read. */
class SmbHostileAddressTest {
    @Test
    fun aHostileAddressIsRefused() {
        val hostile = listOf(
            "", " ", "nas", "smb://", "smb://alex:pw@nas/Movies", "smb://nas:0/Movies", "smb://nas:70000/Movies", "smb://nas:x/Movies", "http://nas/Movies", "file:///x/y",
            "nas/Mov\u0000ies", "nas/Movies\nX", "\\\\nas\\Movies\u202Egpj", "x".repeat(100_000), "nas/" + "a/".repeat(5000), "//:445/share",
        )
        for (address in hostile) assertNull(SmbConnector.parse(address), address.take(40).replace("\u0000", "<NUL>"))
        assertNotNull(SmbConnector.parse("\\\\nas\\Movies\\Films"))
    }

    @Test
    fun anyTextAtAllIsAnsweredWithoutAFailure() {
        val random = Random(445)
        val pieces = listOf("smb", "://", "/", "\\", ":", "445", "nas", "share", "@", ".", "..", "\u0000", " ", "ü", "😀", "[", "]", "%")
        repeat(30_000) {
            val text = buildString { repeat(random.nextInt(0, 12)) { append(pieces.random(random)) } }
            val share = SmbConnector.parse(text)
            if (share != null) assertTrue(share.host.isNotBlank() && share.port in 1..65535 && share.share.isNotBlank(), text)
        }
    }
}
