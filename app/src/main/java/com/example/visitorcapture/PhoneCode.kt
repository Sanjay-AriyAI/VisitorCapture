package com.example.visitorcapture

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Locale

/**
 * International dialling codes ("+91", "+65", "+971"), worked out offline: libphonenumber ships its data inside the app.
 *
 * A visitor's code comes from the first card number written with one ("+65 6123 4567", "0065 6123 4567"); otherwise
 * from a number's shape (an 11-digit Chinese mobile is +86); otherwise from the country printed on the card.
 * When none of these gives it away the code stays empty for staff to fill in.
 */
object PhoneCode {
    private val util: PhoneNumberUtil by lazy { PhoneNumberUtil.getInstance() }

    /** Spellings seen on cards that the English country names do not cover, mapped to ISO regions. */
    private val ALIASES = mapOf(
        "bharat" to "IN", "ind" to "IN",
        "usa" to "US", "u.s.a" to "US", "us" to "US", "united states of america" to "US", "america" to "US",
        "uk" to "GB", "u.k" to "GB", "great britain" to "GB", "britain" to "GB", "england" to "GB", "scotland" to "GB",
        "uae" to "AE", "u.a.e" to "AE", "emirates" to "AE", "dubai" to "AE", "abu dhabi" to "AE",
        "turkey" to "TR", "türkiye" to "TR", "turkiye" to "TR",
        "south korea" to "KR", "korea" to "KR", "republic of korea" to "KR",
        "russia" to "RU", "russian federation" to "RU", "iran" to "IR", "vietnam" to "VN", "viet nam" to "VN",
        "czech republic" to "CZ", "czechia" to "CZ", "taiwan" to "TW", "hong kong" to "HK", "macau" to "MO",
        "holland" to "NL", "burma" to "MM", "ivory coast" to "CI", "saudi" to "SA", "ksa" to "SA",
    )

    /** English country name (lower case) -> ISO region, built once from the platform's own locale data. */
    private val NAMES: Map<String, String> by lazy {
        Locale.getISOCountries().associateBy { Locale("", it).getDisplayCountry(Locale.ENGLISH).lowercase(Locale.ROOT) }
    }

    /** ISO region ("IN") for a country as typed or read off a card ("India", "UAE", "U.S.A."); null if unknown. */
    fun regionOf(country: String): String? {
        val c = country.trim().trimEnd('.').lowercase(Locale.ROOT)
        if (c.isEmpty()) return null
        ALIASES[c]?.let { return it }
        NAMES[c]?.let { return it }
        val iso = c.uppercase(Locale.ROOT)
        return iso.takeIf { it.length == 2 && it in util.supportedRegions }
    }

    /** "+65" for "SG"; "" for an unknown region. */
    private fun codeOfRegion(region: String): String = util.getCountryCodeForRegion(region).takeIf { it > 0 }?.let { "+$it" }.orEmpty()

    /** The code for [country] ("Singapore" -> "+65"); "" when the country is blank or unknown. */
    fun forCountry(country: String): String = regionOf(country)?.let(::codeOfRegion).orEmpty()

    /** Digits after the international prefix ("+" or "00"), or null if [number] is written without one. */
    private fun international(number: String): String? {
        val t = number.trim()
        val rest = when {
            t.startsWith("+") -> t.drop(1)
            t.startsWith("00") -> t.drop(2)
            else -> return null
        }
        return rest.filter(Char::isDigit).ifEmpty { null }
    }

    /** The code written at the front of [number] ("+65 6123 4567" -> "+65"); null if it has none or it is not a real code. */
    fun fromNumber(number: String): String? {
        val digits = international(number) ?: return null
        return try {
            "+" + util.parse("+$digits", "ZZ").countryCode
        } catch (e: NumberParseException) {
            null
        }
    }

    /**
     * The code a number written without one gives away by its shape. Only mainland China mobiles are told apart this
     * reliably: 11 digits starting with 1 ("138 0013 8000"), checked against China's real mobile ranges so a US
     * "1 415 555 0100" does not pass. Anything else returns null.
     */
    fun fromShape(number: String): String? {
        val t = number.trim()
        if (t.startsWith("+") || t.startsWith("00")) return null
        val d = t.filter(Char::isDigit)
        if (d.length != 11 || !d.startsWith("1")) return null
        return try {
            val n = util.parse(d, "CN")
            if (util.isValidNumberForRegion(n, "CN") && util.getNumberType(n) == PhoneNumberUtil.PhoneNumberType.MOBILE) "+86" else null
        } catch (e: NumberParseException) {
            null
        }
    }

    /**
     * The visitor's code: from the first number that carries one ("+65 ..."), else from a number's shape (a Chinese
     * mobile is +86), else from the [country] on the card. "" when nothing gives it away.
     */
    fun detect(numbers: List<String>, country: String): String =
        numbers.firstNotNullOfOrNull(::fromNumber) ?: numbers.firstNotNullOfOrNull(::fromShape) ?: forCountry(country)

    /** [number] without [code] in front: ("+91 98765 43210", "+91") -> "98765 43210". Other numbers are returned trimmed. */
    fun stripCode(number: String, code: String): String {
        val t = number.trim()
        if (fromNumber(t) != code) return t
        val digits = code.removePrefix("+")
        val afterPrefix = (if (t.startsWith("+")) t.drop(1) else t.drop(2)).trimStart()
        // Walk past the code's digits, which may be split by separators in odd OCR output ("+9 1 98765 ...").
        var i = 0; var seen = 0
        while (i < afterPrefix.length && seen < digits.length) {
            if (afterPrefix[i].isDigit()) seen++
            i++
        }
        return afterPrefix.drop(i).trimStart(' ', '-', '.', ')', '/').removePrefix("(0)").trim()
    }

    /** Longest possible international number, code included (ITU E.164). */
    const val MAX_DIGITS = 15

    /**
     * What is kept while typing a number (outside the Indian 10-digit rule): digits only, as many as the code leaves room
     * for, so "+91" allows 13, "+971" 12 and "+1" 14.
     */
    fun typingNumber(s: String, code: String): String {
        // A leading "+" is kept so "+65..." can be typed key by key; the code moves to the Code field once it is complete.
        val plus = if (s.trimStart().startsWith("+")) "+" else ""
        return plus + s.filter(Char::isDigit).take(MAX_DIGITS - code.count(Char::isDigit))
    }

    /**
     * The code for a number typed without one, worked out when the field is left. Returns (code, number to keep), or
     * null when the number does not give its country away. In order:
     *  1. written with "+" / "00" ("+65 6123 4567")
     *  2. a Chinese mobile by its shape (see [fromShape])
     *  3. typed with its code but no "+" ("919876543210", "14155550100"): the code is split off if the rest is a real number
     *  4. a number that is valid in exactly one country's numbering plan, or, when several fit (most plain numbers do),
     *     the [homeCountry] if it is one of them: "98765 43210" typed at an Indian stand is +91
     */
    fun guess(number: String, homeCountry: String = ""): Pair<String, String>? {
        val t = number.trim()
        val d = t.filter(Char::isDigit)
        if (d.length < 7) return null
        fromNumber(t)?.let { return it to stripCode(t, it) }
        fromShape(t)?.let { return it to t }
        if (d.length >= 11 && !d.startsWith("0")) try {
            val n = util.parse("+$d", "ZZ")
            if (util.isValidNumber(n)) return "+${n.countryCode}" to util.getNationalSignificantNumber(n)
        } catch (e: NumberParseException) { /* not a code in front */ }
        val fits = util.supportedRegions.filter { r ->
            try { util.isValidNumberForRegion(util.parse(d, r), r) } catch (e: NumberParseException) { false }
        }
        val codes = fits.mapTo(HashSet()) { util.getCountryCodeForRegion(it) }
        val home = regionOf(homeCountry) ?: "IN"
        val code = codes.singleOrNull() ?: util.getCountryCodeForRegion(home).takeIf { home in fits }
        return code?.let { "+$it" to t }
    }

    /** What is kept while typing a code: a "+" and at most 3 digits. */
    fun typing(s: String): String = s.filter(Char::isDigit).take(3).let { if (it.isEmpty()) "" else "+$it" }

    /** True for a real country code ("+91", "+1", "+971"). */
    fun isValid(code: String): Boolean {
        if (!code.startsWith("+")) return false
        val n = code.drop(1).toIntOrNull()?.takeIf { it > 0 } ?: return false
        return util.getRegionCodeForCountryCode(n) != "ZZ"   // "ZZ" = no such code
    }

    /**
     * The number with its code, for the log, exports and dialling: ("+91", "98765 43210") -> "+91 98765 43210".
     * A number that already starts with "+" is left alone; a domestic trunk "0" is dropped ("098765..." -> "98765...").
     */
    fun full(code: String, number: String): String {
        val n = number.trim()
        if (n.isEmpty() || code.isBlank() || n.startsWith("+")) return n
        // Italy keeps its leading 0 in international form.
        val national = if (code == "+39") n else n.trimStart('0').trimStart()
        return "$code $national"
    }
}
