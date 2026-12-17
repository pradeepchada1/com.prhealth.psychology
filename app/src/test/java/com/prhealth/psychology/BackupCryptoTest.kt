package com.prhealth.psychology

import org.junit.Assert.*
import org.junit.Test

class BackupCryptoTest {
    private val password = "A-Neuro-Test-2026"

    @Test fun encryptedBackupRoundTripsExactly() {
        val original = """{"format":"MANOVIRA_LOCAL_BACKUP","schemaVersion":2,"privateNote":"mood journal"}"""
        val encrypted = BackupCrypto.encrypt(original.toByteArray(Charsets.UTF_8), password)
        val restored = BackupCrypto.decrypt(password, encrypted.salt, encrypted.iv, encrypted.ciphertext, encrypted.iterations)
        assertEquals(original, String(restored, Charsets.UTF_8))
        assertEquals(210_000, encrypted.iterations)
    }

    @Test fun incorrectPasswordIsRejected() {
        val encrypted = BackupCrypto.encrypt("private data".toByteArray(), password)
        try { BackupCrypto.decrypt("incorrect-password", encrypted.salt, encrypted.iv, encrypted.ciphertext, encrypted.iterations); fail("Wrong password decrypted backup") }
        catch (_: Exception) { }
    }

    @Test fun modifiedCiphertextIsRejected() {
        val encrypted = BackupCrypto.encrypt("private data".toByteArray(), password)
        val altered = encrypted.ciphertext.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        try { BackupCrypto.decrypt(password, encrypted.salt, encrypted.iv, altered, encrypted.iterations); fail("Tampered ciphertext authenticated") }
        catch (_: Exception) { }
    }

    @Test fun everyExportUsesFreshSaltAndNonce() {
        val data = "same backup".toByteArray()
        val first = BackupCrypto.encrypt(data, password)
        val second = BackupCrypto.encrypt(data, password)
        assertFalse(first.salt.contentEquals(second.salt))
        assertFalse(first.iv.contentEquals(second.iv))
    }

    @Test fun legacyAndCurrentBackupSchemasRemainSupported() {
        assertTrue(BackupCrypto.supportsLegacySchema(1))
        assertTrue(BackupCrypto.supportsLegacySchema(2))
        assertTrue(BackupCrypto.supportsLegacySchema(3))
        assertFalse(BackupCrypto.supportsLegacySchema(0))
        assertFalse(BackupCrypto.supportsLegacySchema(4))
        assertFalse(BackupCrypto.isEncryptedFormat(BackupCrypto.LEGACY_FORMAT))
        assertTrue(BackupCrypto.isEncryptedFormat(BackupCrypto.ENCRYPTED_FORMAT))
    }

    @Test fun unsafeIterationCountIsRejected() {
        val encrypted = BackupCrypto.encrypt("private data".toByteArray(), password)
        try { BackupCrypto.decrypt(password, encrypted.salt, encrypted.iv, encrypted.ciphertext, 1); fail("Unsafe iteration count accepted") }
        catch (_: IllegalArgumentException) { }
    }
}
