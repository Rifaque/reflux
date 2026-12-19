package dev.reflux.core.update

import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/** Ed25519 as the JDK has it (15 and later); an unreadable key or a signature that does not verify is `false`, never an error. */
object Ed25519Verifier : SignatureCheck {
    // The fixed head of a SubjectPublicKeyInfo for an Ed25519 key; the 32 raw bytes follow.
    private val SPKI = byteArrayOf(0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00)

    override fun verifies(publicKey: ByteArray, message: ByteArray, signature: ByteArray): Boolean = runCatching {
        val key = KeyFactory.getInstance("Ed25519").generatePublic(X509EncodedKeySpec(SPKI + publicKey))
        Signature.getInstance("Ed25519").run { initVerify(key); update(message); verify(signature) }
    }.getOrDefault(false)
}
