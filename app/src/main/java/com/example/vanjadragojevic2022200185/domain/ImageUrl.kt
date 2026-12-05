package com.example.vanjadragojevic2022200185.domain

/**
 * Priprema adresu slike (cover) iz Firestore-a pre ucitavanja.
 * Android od API 28 podrazumevano blokira http:// saobracaj, pa se slika sa
 * "http://" adrese tiho ne ucita (prazna ikonica). Zato se sema podize na https.
 */
object ImageUrl {
    fun normalize(raw: String?): String? {
        val url = raw?.trim().orEmpty()
        return when {
            url.isEmpty() -> null
            url.startsWith("http://", ignoreCase = true) -> "https://" + url.substring(7)
            else -> url
        }
    }
}
