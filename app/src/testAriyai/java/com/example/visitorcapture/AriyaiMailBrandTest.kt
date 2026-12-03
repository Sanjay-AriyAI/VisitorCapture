package com.example.visitorcapture

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AriyaiMailBrandTest {
    private fun mailText() = Brand.signature + Brand.intro.joinToString { it.first } +
        ThankYou.companyHtml(Brand.name, Brand.companyDefaults)

    @Test fun contactsAreAriyaisOwn() {
        val h = ThankYou.companyHtml(Brand.name, Brand.companyDefaults)
        listOf("tel:+917373036034\"", "mailto:reachus@ariyaitech.com\"", "href=\"https://www.ariyaitech.com\"",
            "Coimbatore – 641014").forEach { assertTrue("missing: $it", h.contains(it)) }
    }

    @Test fun nothingInTheMailSaysNaren() {
        assertFalse(mailText().contains("naren", ignoreCase = true))
        assertFalse(BuildConfig.SMTP_FROM_NAME.contains("naren", ignoreCase = true))
    }
}
