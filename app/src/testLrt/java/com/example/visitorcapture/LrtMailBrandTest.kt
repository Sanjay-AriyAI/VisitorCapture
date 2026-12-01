package com.example.visitorcapture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** LRT mails speak for LEED or LCI when only that product was picked, and for LRT otherwise. */
class LrtMailBrandTest {
    private fun visitor(products: String) = Visitor(uid = "u1", deviceName = "Stand-A", name = "Anil Kumar", title = "",
        company = "Sunrise Textiles", email = "anil@sunrise.example", phone = "", customerType = "Customer", products = products,
        otherDetail = "", cardPhotoPath = null, createdAt = 0L)

    private fun check(products: String, name: String, logo: Int) {
        val v = visitor(products)
        val plain = ThankYou.body(v, "Lakshmi")
        val html = ThankYou.htmlBody(v, "Lakshmi")
        assertTrue(plain.contains("THANK YOU FOR VISITING $name!"))
        assertTrue(plain.trimEnd().endsWith("Warm regards,\nTEAM $name"))
        assertTrue(html.contains("THANK YOU FOR VISITING $name!"))
        assertTrue(html.contains(">TEAM $name</div>"))
        assertEquals(logo, ThankYou.mailLogoId(v))
    }

    @Test fun leedAloneIsLeed() = check("LEED", "LEED", R.drawable.leed_logo)
    @Test fun lciAloneIsLci() = check("LCI", "LCI", R.drawable.lci_logo)
    @Test fun lrtProductsStayLrt() = check("Ring Traveller; Application Tools; Bobbin Holders", "LRT", R.drawable.lrt_logo)
    @Test fun aMixStaysLrt() = check("LEED; LCI", "LRT", R.drawable.lrt_logo)
}
