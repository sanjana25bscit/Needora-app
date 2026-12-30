package com.needora.app

import com.needora.app.data.auth.AuthValidator
import com.needora.app.data.auth.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraAuthTest {
    @Test
    fun validateFullName_acceptsValidAndRejectsShortOrBlank() {
        assertNull(AuthValidator.validateFullName("Aarav Kumar"))
        assertNotNull(AuthValidator.validateFullName("   "))
        assertNotNull(AuthValidator.validateFullName("A"))
    }

    @Test
    fun validateEmail_checksFormat() {
        assertNull(AuthValidator.validateEmail("user@needora.org"))
        assertNotNull(AuthValidator.validateEmail(""))
        assertNotNull(AuthValidator.validateEmail("invalid-email"))
        assertNotNull(AuthValidator.validateEmail("user@domain"))
    }

    @Test
    fun validatePhone_checksDigitCount() {
        assertNull(AuthValidator.validatePhone("+91 98765 43210"))
        assertNull(AuthValidator.validatePhone("9876543210"))
        assertNotNull(AuthValidator.validatePhone(""))
        assertNotNull(AuthValidator.validatePhone("12345"))
    }

    @Test
    fun validatePassword_requiresLengthLetterAndDigit() {
        assertNull(AuthValidator.validatePassword("Needora2026"))
        assertNotNull(AuthValidator.validatePassword(""))
        assertNotNull(AuthValidator.validatePassword("short1"))
        assertNotNull(AuthValidator.validatePassword("onlyletters"))
        assertNotNull(AuthValidator.validatePassword("1234567890"))
    }

    @Test
    fun validateConfirmPassword_requiresExactMatch() {
        assertNull(AuthValidator.validateConfirmPassword("Needora2026", "Needora2026"))
        assertNotNull(AuthValidator.validateConfirmPassword("Needora2026", ""))
        assertNotNull(AuthValidator.validateConfirmPassword("Needora2026", "Different1"))
    }

    @Test
    fun passwordHasher_usesRandomSaltAndVerifiesCorrectly() {
        val hash1 = PasswordHasher.hashPassword("SafePass123")
        val hash2 = PasswordHasher.hashPassword("SafePass123")

        assertNotEquals(hash1, hash2)
        assertEquals(2, hash1.split(":").size)
        assertTrue(PasswordHasher.verifyPassword("SafePass123", hash1))
        assertFalse(PasswordHasher.verifyPassword("WrongPass123", hash1))
        assertFalse(PasswordHasher.verifyPassword("SafePass123", "malformed"))
    }
}
