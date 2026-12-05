package com.example.vanjadragojevic2022200185.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageUrlTest {

    @Test
    fun nullBlankAndEmpty_returnNull() {
        assertNull(ImageUrl.normalize(null))
        assertNull(ImageUrl.normalize(""))
        assertNull(ImageUrl.normalize("   "))
    }

    @Test
    fun httpIsUpgradedToHttps() {
        assertEquals("https://example.com/a.jpg", ImageUrl.normalize("http://example.com/a.jpg"))
        assertEquals("https://example.com/a.jpg", ImageUrl.normalize("HTTP://example.com/a.jpg"))
    }

    @Test
    fun httpsIsKeptAndTrimmed() {
        assertEquals("https://example.com/a.jpg", ImageUrl.normalize("  https://example.com/a.jpg "))
    }
}
