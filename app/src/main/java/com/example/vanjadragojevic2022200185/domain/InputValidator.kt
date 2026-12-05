package com.example.vanjadragojevic2022200185.domain

/** Greske koje validacija moze da vrati; poruke za korisnika odredjuju aktivnosti. */
enum class ValidationError { INVALID_EMAIL, PASSWORD_TOO_SHORT, PASSWORD_MISMATCH }

/**
 * Cista Kotlin logika (bez Android klasa) pa se testira obicnim JUnit testovima na JVM-u.
 * Ranije je ista provera bila ugradjena u LoginActivity i SignupActivity.
 */
object InputValidator {

    const val MIN_PASSWORD_LENGTH = 6

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9](?:[A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?" +
            "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$"
    )

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    /** @return prva pronadjena greska ili null ako su podaci ispravni */
    fun validateLogin(email: String, password: String): ValidationError? = when {
        !isValidEmail(email) -> ValidationError.INVALID_EMAIL
        !isValidPassword(password) -> ValidationError.PASSWORD_TOO_SHORT
        else -> null
    }

    /** @return prva pronadjena greska ili null ako su podaci ispravni */
    fun validateSignup(email: String, password: String, confirmPassword: String): ValidationError? =
        validateLogin(email, password)
            ?: if (password != confirmPassword) ValidationError.PASSWORD_MISMATCH else null
}
