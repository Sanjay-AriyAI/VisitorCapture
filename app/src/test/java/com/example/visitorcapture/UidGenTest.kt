package com.example.visitorcapture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UidGenTest {
    private val at = 1_794_000_000_000L

    @Test fun staffNameGivesThreeUppercaseLetters() {
        assertTrue(UidGen.prefix("Sivabalan R", "moto g54", "K7Q", at).startsWith("SIV-K7Q-"))
    }

    @Test fun fallsBackToDeviceThenVis() {
        assertTrue(UidGen.prefix("", "moto g54", "K7Q", at).startsWith("MOT-"))
        assertTrue(UidGen.prefix("", "", "K7Q", at).startsWith("VIS-"))
    }

    @Test fun accentsAndShortNamesAreHandled() {
        assertTrue(UidGen.prefix("Éa", "", "K7Q", at).startsWith("EAX-"))
    }

    @Test fun formatIsStaffDeviceMonthDayTimeSeq() {
        val uid = UidGen.withSeq(UidGen.prefix("Siva", "d", "K7Q", at), 0)
        assertTrue(uid, uid.matches(Regex("SIV-K7Q-\\d{4}-\\d{4}-0001")))
        assertEquals("0002", UidGen.withSeq("X-", 1).takeLast(4))
    }

    @Test fun stillPassesTheImportUidCheck() {
        val uid = UidGen.withSeq(UidGen.prefix("Siva", "d", "K7Q", at), 9998)
        assertTrue(uid.matches(Regex("[A-Za-z0-9-]{8,64}")))
    }

    /** The bug this guards against: Sanjay and Sandeep on two phones, same minute, both got SAN-01-0930-0001. */
    @Test fun samePrefixStaffOnTwoPhonesInTheSameMinuteDoNotCollide() {
        val phoneA = UidGen.withSeq(UidGen.prefix("Sanjay", "tab 1", "K7Q", at), 0)
        val phoneB = UidGen.withSeq(UidGen.prefix("Sandeep", "tab 2", "M3X", at), 0)
        assertNotEquals(phoneA, phoneB)
    }

    @Test fun deviceCodeIsThreeUnambiguousCharacters() {
        val rnd = java.util.Random(42)
        repeat(500) {
            val c = UidGen.newDeviceCode(rnd)
            assertTrue(c, c.matches(Regex("[2-9A-HJ-NP-Z]{3}")))
        }
    }
}
