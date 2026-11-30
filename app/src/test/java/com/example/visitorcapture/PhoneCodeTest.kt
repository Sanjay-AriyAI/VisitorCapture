package com.example.visitorcapture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneCodeTest {
    @Test fun codeWrittenOnTheNumber() {
        assertEquals("+91", PhoneCode.fromNumber("+91 98765 43210"))
        assertEquals("+65", PhoneCode.fromNumber("+65 6123 4567"))
        assertEquals("+971", PhoneCode.fromNumber("+971-4-123 4567"))
        assertEquals("+44", PhoneCode.fromNumber("0044 20 7946 0958"))
        assertEquals("+1", PhoneCode.fromNumber("+1 (415) 555-0100"))
        assertNull(PhoneCode.fromNumber("98765 43210"))     // no code written
        assertNull(PhoneCode.fromNumber("0422 2673333"))    // a trunk 0, not an international 00
    }

    @Test fun codeFromCountry() {
        assertEquals("+91", PhoneCode.forCountry("India"))
        assertEquals("+65", PhoneCode.forCountry("Singapore"))
        assertEquals("+971", PhoneCode.forCountry("UAE"))
        assertEquals("+971", PhoneCode.forCountry("United Arab Emirates"))
        assertEquals("+1", PhoneCode.forCountry("U.S.A."))
        assertEquals("+44", PhoneCode.forCountry("United Kingdom"))
        assertEquals("+90", PhoneCode.forCountry("Türkiye"))
        assertEquals("+82", PhoneCode.forCountry("South Korea"))
        assertEquals("+49", PhoneCode.forCountry("germany"))
        assertEquals("+880", PhoneCode.forCountry("Bangladesh"))
    }

    @Test fun unknownCountryGivesNoCode() {
        assertEquals("", PhoneCode.forCountry(""))
        assertEquals("", PhoneCode.forCountry("Atlantis"))
    }

    @Test fun detectPrefersTheNumber() {
        // A Singapore number on a card from an Indian company abroad: the number wins over the country.
        assertEquals("+65", PhoneCode.detect(listOf("6123 4567", "+65 9123 4567"), "India"))
        assertEquals("+66", PhoneCode.detect(listOf("02 123 4567"), "Thailand"))
    }

    @Test fun nothingDetectedLeavesTheCodeEmpty() {
        assertEquals("", PhoneCode.detect(listOf("98765 43210"), ""))     // no code, no telling shape, no country
        assertEquals("", PhoneCode.detect(emptyList(), ""))
    }

    @Test fun chineseMobilesAreRecognisedByShape() {
        assertEquals("+86", PhoneCode.fromShape("138 0013 8000"))
        assertEquals("+86", PhoneCode.fromShape("13912345678"))
        assertEquals("+86", PhoneCode.fromShape("186-1234-5678"))
        assertEquals("+86", PhoneCode.detect(listOf("138 0013 8000"), ""))
        assertEquals("+86", PhoneCode.detect(listOf("138 0013 8000"), "India"))    // the number's shape beats the country
        assertEquals("+86", PhoneCode.detect(listOf("+86 138 0013 8000"), ""))
        assertNull(PhoneCode.fromShape("1 415 555 0100"))     // US number with its leading 1, also 11 digits
        assertNull(PhoneCode.fromShape("98765 43210"))        // Indian mobile
        assertNull(PhoneCode.fromShape("+86 138 0013 8000"))  // already written with its code (see fromNumber)
    }

    @Test fun stripCode() {
        assertEquals("98765 43210", PhoneCode.stripCode("+91 98765 43210", "+91"))
        assertEquals("9876543210", PhoneCode.stripCode("+919876543210", "+91"))
        assertEquals("4-123 4567", PhoneCode.stripCode("+971-4-123 4567", "+971"))
        assertEquals("20 7946 0958", PhoneCode.stripCode("+44 (0)20 7946 0958", "+44"))
        assertEquals("20 7946 0958", PhoneCode.stripCode("0044 20 7946 0958", "+44"))
        assertEquals("+65 6123 4567", PhoneCode.stripCode("+65 6123 4567", "+91"))   // another country's number is kept whole
        assertEquals("98765 43210", PhoneCode.stripCode(" 98765 43210 ", "+91"))
    }

    @Test fun fullNumber() {
        assertEquals("+91 98765 43210", PhoneCode.full("+91", "98765 43210"))
        assertEquals("+91 9876543210", PhoneCode.full("+91", "09876543210"))       // trunk 0 dropped
        assertEquals("+39 06 1234 5678", PhoneCode.full("+39", "06 1234 5678"))     // Italy keeps its 0
        assertEquals("+65 6123 4567", PhoneCode.full("+91", "+65 6123 4567"))       // already international
        assertEquals("98765 43210", PhoneCode.full("", "98765 43210"))             // old record without a code
        assertEquals("", PhoneCode.full("+91", ""))
    }

    @Test fun foreignNumbersMayBeLongerThanTen() {
        assertEquals("15112345678", PhoneCode.typingNumber("1511 2345678", "+49"))      // German mobile, 11 digits
        assertEquals("8123456789012", PhoneCode.typingNumber("812-3456-789012", "+62")) // 13 digits, room left by +62
        assertEquals("1234567890123", PhoneCode.typingNumber("123456789012345678", "+91"))  // capped: 15 with the code
        assertEquals("123456789012345", PhoneCode.typingNumber("123456789012345678", ""))
    }

    @Test fun guessWhenTheFieldIsLeft() {
        assertEquals("+65" to "6123 4567", PhoneCode.guess("+65 6123 4567"))          // written with +
        assertEquals("+44" to "20 7946 0958", PhoneCode.guess("0044 20 7946 0958"))   // written with 00
        assertEquals("+86" to "13800138000", PhoneCode.guess("13800138000"))           // Chinese mobile
        assertEquals("+91" to "9876543210", PhoneCode.guess("919876543210"))           // code typed without +
        assertEquals("+1" to "4155550100", PhoneCode.guess("14155550100"))
        assertEquals("+49" to "15112345678", PhoneCode.guess("4915112345678"))
        // Plain numbers fit several countries: the home country wins when it is one of them (India when none is set).
        assertEquals("+91" to "98765 43210", PhoneCode.guess("98765 43210"))
        assertEquals("+91" to "0422 2673333", PhoneCode.guess("0422 2673333"))
        assertEquals("+65" to "6123 4567", PhoneCode.guess("6123 4567", "Singapore"))
        assertNull(PhoneCode.guess("6123 4567"))                                         // not a valid Indian number, fits many others
        assertNull(PhoneCode.guess("12345"))                                             // too short to tell
        assertNull(PhoneCode.guess(""))
    }

    @Test fun typingKeepsALeadingPlus() {
        assertEquals("+6", PhoneCode.typingNumber("+6", ""))
        assertEquals("+65612", PhoneCode.typingNumber("+65 612", ""))
        assertEquals("98765", PhoneCode.typingNumber("98-765", ""))
    }

    @Test fun typingAndValidity() {
        assertEquals("+91", PhoneCode.typing("91"))
        assertEquals("+971", PhoneCode.typing("+9712"))
        assertEquals("", PhoneCode.typing("+"))
        assertTrue(PhoneCode.isValid("+91"))
        assertTrue(PhoneCode.isValid("+1"))
        assertTrue(PhoneCode.isValid("+971"))
        assertFalse(PhoneCode.isValid("+999"))
        assertFalse(PhoneCode.isValid("91"))
        assertFalse(PhoneCode.isValid(""))
    }
}
