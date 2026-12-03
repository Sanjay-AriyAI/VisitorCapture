package com.example.visitorcapture

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Memory
import androidx.compose.ui.graphics.Color

/** ARIYAI build: same products, catalogue and mail as Naren (src/narenCatalog), with ARIYAI's name, colours and logo. */
object Brand : BrandSpec {
    override val name = "ARIYAI"
    override val logoDescription = "ARIYAI"
    // Pink and blue lettering on a transparent background: always shown on its white plate.
    override val logo: Int? = R.drawable.ariyai_logo
    override val logoOnDark: Int? = null

    /**
     * Deep blue page (from the logo's steel blue) with the logo's magenta as the accent (buttons, progress rail),
     * white text on it. Keep res/values/colors.xml brand_bg in step with [AppColors.bg] so the launch window matches.
     */
    override val colors = AppColors(
        bg = Color(0xFF123C5A), bgDeep = Color(0xFF0C2C44), card = Color(0xFF18496B), cardActive = Color(0xFF1F5880),
        text = Color(0xFFFFFFFF), textDim = Color(0xFFDDEAF4), muted = Color(0xFFA8C2D6),
        accent = Color(0xFFE5258C), accentText = Color(0xFFFF8CC6), onAccent = Color(0xFFFFFFFF),
        danger = Color(0xFFE07B39), dangerText = Color(0xFFFFE1CC), outline = Color(0x40FFFFFF), isDark = true)

    override val signature = "TEAM ARIYAI"
    // Same contact details as Naren for now; change here once ARIYAI has its own.
    override val companyDefaults = CompanyInfo(
        phone = "+91 98429 91141 / +91 99655 16076",
        email = "export@narenonline.com / customerssupport@narenonline.com",
        website = "https://narengroup.in")
    override val intro = listOf(
        "A BIG THANK YOU FOR CONNECTING WITH ARIYAI AT INDIA ITME 2026!" to true,
        "It was a pleasure welcoming you to the ARIYAI Pavilion at Greater Noida. We sincerely appreciate your valuable " +
            "time, interest, and the opportunity to connect with you." to false,
        "We believe great partnerships begin with meaningful connections and look forward to building a strong and lasting " +
            "business relationship." to false,
        "DISCOVER THE WORLD OF ARIYAI!" to true,
        "Explore our product catalogue through the link below and discover our range of innovative textile machinery solutions." to false,
        "Catalogue Link: https://drive.google.com/drive/folders/1C3d6lmh5TtbQhDpH47kYtNHB-zKqzVu3" to false,
        "Thank you for being part of our journey!" to false,
        "LET'S CONNECT, COLLABORATE & GROW TOGETHER!" to true)

    override val products = listOf("Mechanical Spares", "Electronics Spares", "Retrofits", "Other Products")
    override val otherProduct = "Other Products"
    override val mailShowsProfile = false
    /** ARIYAI deep blue band with the magenta accent, like the app. */
    override val mailColors = MailColors(
        band = "#123C5A", bandSubtle = "#CFE0EC", bandFaint = "#A3BED2", text = "#0E2F47",
        accent = "#E5258C", onAccent = "#FFFFFF", accentDark = "#B0166A",
        tint = "#FDEEF6", tintBorder = "#F5B8D8", chipText = "#8A0F52")
    override fun productIcon(product: String) = when (product) {
        "Mechanical Spares" -> Icons.Default.Build
        "Electronics Spares" -> Icons.Default.Memory
        "Retrofits" -> Icons.Default.Autorenew
        else -> Icons.Default.Inventory2
    }
    override fun machinesFor(product: String) = NarenCatalog.machinesFor(product)
    override fun catalogHint(product: String) = when (product) {
        "Retrofits" -> "Tap a machine, then tick the retrofits wanted under each make."
        "Other Products" -> "Tap every spare part the visitor is interested in."
        else -> "Tap a machine, then tick every make or model you deal with."
    }
}
