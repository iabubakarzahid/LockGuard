package com.lockguard.feature.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {
    private val iterations = 1_000 // keep unit tests fast

    @Test fun correctPinVerifies() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("2468", salt, iterations)
        assertTrue(PinHasher.verify("2468", salt, hash, iterations))
    }

    @Test fun wrongPinFails() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("2468", salt, iterations)
        assertFalse(PinHasher.verify("2469", salt, hash, iterations))
    }

    @Test fun saltsMakeHashesDifferent() {
        val a = PinHasher.hash("1234", PinHasher.newSalt(), iterations)
        val b = PinHasher.hash("1234", PinHasher.newSalt(), iterations)
        assertFalse(a.contentEquals(b))
    }

    @Test fun policy() {
        assertTrue(PinPolicy.isValid("1234"))
        assertTrue(PinPolicy.isValid("12345678"))
        assertFalse(PinPolicy.isValid("123"))
        assertFalse(PinPolicy.isValid("123456789"))
        assertFalse(PinPolicy.isValid("12a4"))
    }
}