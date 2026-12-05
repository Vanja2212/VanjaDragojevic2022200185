package com.example.vanjadragojevic2022200185.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test
    fun validEmails_areAccepted() {
        listOf("a@b.com", "vanja.dragojevic@singidunum.ac.rs", "user+tag@mail.example.org", "A_B-1@x-y.io")
            .forEach { assertTrue("$it treba da prodje", InputValidator.isValidEmail(it)) }
    }

    @Test
    fun invalidEmails_areRejected() {
        listOf("", "plainaddress", "@no-user.com", "user@", "user@domain", "user@@domain.com",
            "user name@domain.com", "user@domain.c", "user@-domain.com")
            .forEach { assertFalse("$it ne sme da prodje", InputValidator.isValidEmail(it)) }
    }

    @Test
    fun password_minimumLengthIsSix() {
        assertFalse(InputValidator.isValidPassword("12345"))
        assertTrue(InputValidator.isValidPassword("123456"))
        assertTrue(InputValidator.isValidPassword("mnogo-duza-lozinka"))
    }

    @Test
    fun login_returnsNullWhenValid() {
        assertNull(InputValidator.validateLogin("a@b.com", "secret1"))
    }

    @Test
    fun login_reportsEmailBeforePassword() {
        assertEquals(ValidationError.INVALID_EMAIL, InputValidator.validateLogin("bad", "1"))
    }

    @Test
    fun login_reportsShortPassword() {
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, InputValidator.validateLogin("a@b.com", "123"))
    }

    @Test
    fun signup_returnsNullWhenPasswordsMatch() {
        assertNull(InputValidator.validateSignup("a@b.com", "secret1", "secret1"))
    }

    @Test
    fun signup_reportsMismatch() {
        assertEquals(
            ValidationError.PASSWORD_MISMATCH,
            InputValidator.validateSignup("a@b.com", "secret1", "secret2"),
        )
    }

    @Test
    fun signup_isCaseSensitiveForPasswords() {
        assertEquals(
            ValidationError.PASSWORD_MISMATCH,
            InputValidator.validateSignup("a@b.com", "Secret1", "secret1"),
        )
    }

    @Test
    fun signup_shortPasswordWinsOverMismatch() {
        assertEquals(
            ValidationError.PASSWORD_TOO_SHORT,
            InputValidator.validateSignup("a@b.com", "123", "456"),
        )
    }
}
