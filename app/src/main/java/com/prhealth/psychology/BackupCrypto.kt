package com.prhealth.psychology

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal object BackupCrypto {
    const val KDF_NAME = "PBKDF2WithHmacSHA256"
    const val CIPHER_NAME = "AES/GCM/NoPadding"
    const val ENCRYPTED_FORMAT = "MANOVIRA_ENCRYPTED_BACKUP"
    const val LEGACY_FORMAT = "MANOVIRA_LOCAL_BACKUP"
    const val ENCRYPTION_VERSION = 1
    const val ITERATIONS = 210_000
    data class EncryptedPayload(val salt: ByteArray, val iv: ByteArray, val ciphertext: ByteArray, val iterations: Int)

    fun supportsLegacySchema(version: Int): Boolean = version in 1..3
    fun isEncryptedFormat(format: String): Boolean = format == ENCRYPTED_FORMAT

    fun encrypt(plainText: ByteArray, password: String): EncryptedPayload {
        require(password.length >= 8) { "Backup password must contain at least 8 characters." }
        val random = SecureRandom()
        val salt = ByteArray(16).also(random::nextBytes)
        val iv = ByteArray(12).also(random::nextBytes)
        val cipher = Cipher.getInstance(CIPHER_NAME)
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(deriveKey(password, salt, ITERATIONS), "AES"), GCMParameterSpec(128, iv))
        cipher.updateAAD(aad(ITERATIONS))
        return EncryptedPayload(salt, iv, cipher.doFinal(plainText), ITERATIONS)
    }

    fun decrypt(password: String, salt: ByteArray, iv: ByteArray, ciphertext: ByteArray, iterations: Int): ByteArray {
        require(password.isNotEmpty())
        require(iterations in 100_000..1_000_000)
        require(salt.size == 16 && iv.size == 12 && ciphertext.size >= 16)
        val cipher = Cipher.getInstance(CIPHER_NAME)
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(deriveKey(password, salt, iterations), "AES"), GCMParameterSpec(128, iv))
        cipher.updateAAD(aad(iterations))
        return cipher.doFinal(ciphertext)
    }

    private fun aad(iterations: Int) = "$ENCRYPTED_FORMAT|$ENCRYPTION_VERSION|$KDF_NAME|$iterations".toByteArray(Charsets.UTF_8)
    private fun deriveKey(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        return try { SecretKeyFactory.getInstance(KDF_NAME).generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
}
