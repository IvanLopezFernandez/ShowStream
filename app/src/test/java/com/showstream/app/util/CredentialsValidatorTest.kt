package com.showstream.app.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Test unitario (JVM, sin emulador) de la validación del formulario. */
class CredentialsValidatorTest {

    @Test
    fun validEmail_isAccepted() {
        assertTrue(CredentialsValidator.isValidEmail("admin@lasalle.es"))
        assertTrue(CredentialsValidator.isValidEmail("  ana.garcia@mail.com  "))
    }

    @Test
    fun invalidEmail_isRejected() {
        assertFalse(CredentialsValidator.isValidEmail(""))
        assertFalse(CredentialsValidator.isValidEmail("admin"))
        assertFalse(CredentialsValidator.isValidEmail("admin@lasalle"))
        assertFalse(CredentialsValidator.isValidEmail("@lasalle.es"))
    }

    @Test
    fun passwordLength_isChecked() {
        assertFalse(CredentialsValidator.isLongEnough("1234567"))
        assertTrue(CredentialsValidator.isLongEnough("admin1234"))
    }
}
