package com.zemen.lexicon.data

import java.text.Normalizer
import java.util.Locale

/**
 * Text utilities that make Amharic dictionary lookup forgiving:
 * homophone folding, punctuation cleanup, Latin transliteration and a small
 * affix stripper for inflected forms.
 */
object AmharicText {

    private val FOLD: Map<Char, Char> = buildMap {
        val groups = listOf(
            "ሀሁሂሃሄህሆ",
            "ሐሑሒሓሔሕሖ",
            "ኀኁኂኃኄኅኆ",
            "ኸኹኺኻኼኽኾ",
            "ሰሱሲሳሴስሶ",
            "ሠሡሢሣሤሥሦ",
            "አኡኢኣኤእኦ",
            "ዐዑዒዓዔዕዖ",
            "ጸጹጺጻጼጽጾ",
            "ፀፁፂፃፄፅፆ",
            "ቀቁቂቃቄቅቆ",
            "ቐቑቒቓቔቕቖ",
        )
        for (group in groups) {
            val canonical = group.first()
            for ((index, ch) in group.withIndex()) {
                put(ch, group[0]) // every member of a homophone row folds to its first member
                if (index == 0) Unit else Unit
            }
            // fold each order to the equivalent order of row 1
            for (index in 1 until group.length) put(group[index], group[index])
            for (row in 1 until 1) Unit
        }
        // Rebuild the fold by order, mapping every alternate row member to the
        // first row's member at the same position.
        val rows = listOf(
            listOf("ሀሁሂሃሄህሆ", "ሐሑሒሓሔሕሖ", "ኀኁኂኃኄኅኆ", "ኸኹኺኻኼኽኾ"),
            listOf("ሰሱሲሳሴስሶ", "ሠሡሢሣሤሥሦ"),
            listOf("አኡኢኣኤእኦ", "ዐዑዒዓዔዕዖ"),
            listOf("ጸጹጺጻጼጽጾ", "ፀፁፂፃፄፅፆ"),
            listOf("ቀቁቂቃቄቅቆ", "ቐቑቒቓቔቕቖ"),
        )
        for (row in rows) {
            val canonical = row[0]
            for (altIndex in 1 until row.size) {
                val alt = row[altIndex]
                for (i in canonical.indices) {
                    put(alt[i], canonical[i])
                }
            }
        }
    }

    private val VOWELS = setOf('a', 'e', 'i', 'o', 'u', 'ə', 'ä', 'ï', 'ë')
    private val ETHIOPIC_PUNCT = setOf('፡', '።', '፣', '፤', '፥', '፦', '፧', '፨')

    fun normalizeAmharic(input: String): String = normalizeEthiopic(input, fold = true)

    /** Same cleanup as [normalizeAmharic] but keeps the spelling as written (no homophone folding). */
    fun normalizeAmharicRaw(input: String): String = normalizeEthiopic(input, fold = false)

    private fun normalizeEthiopic(input: String, fold: Boolean): String {
        if (input.isBlank()) return ""
        val sb = StringBuilder(input.length)
        var lastSpace = false
        for (raw in input) {
            var ch = raw
            if (ch in ETHIOPIC_PUNCT) ch = ' '
            if (fold) ch = FOLD[ch] ?: ch
            if (ch.isWhitespace() || ch == '-' || ch == '–' || ch == '—' || ch == '_') {
                if (!lastSpace && sb.isNotEmpty()) {
                    sb.append(' ')
                    lastSpace = true
                }
            } else {
                sb.append(ch)
                lastSpace = false
            }
        }
        return sb.toString().trim()
    }

    fun normalizeLatin(input: String): String {
        if (input.isBlank()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        val sb = StringBuilder(decomposed.length)
        var lastSpace = false
        for (raw in decomposed) {
            if (Character.getType(raw) == Character.NON_SPACING_MARK.toInt()) continue
            val lower = raw.lowercaseChar()
            when {
                lower.isLetterOrDigit() -> {
                    sb.append(lower)
                    lastSpace = false
                }
                lower == '\'' || lower == '’' || lower == '‘' || lower == '`' ||
                    lower == 'ʾ' || lower == 'ʿ' || lower == 'ʼ' -> Unit
                else -> {
                    if (!lastSpace && sb.isNotEmpty()) {
                        sb.append(' ')
                        lastSpace = true
                    }
                }
            }
        }
        return sb.toString().trim()
    }

    fun latinSkeleton(input: String): String =
        normalizeLatin(input).filterNot { it in VOWELS || it == ' ' }

    /** A forgiving Latin -> Fidel conversion used for transliteration lookup. */
    fun toFidel(inputRaw: String): String {
        val input = normalizeLatin(inputRaw).replace(" ", "")
        if (input.isEmpty()) return ""
        val consonants = listOf(
            "sh" to 'ሸ', "ch" to 'ቸ', "ts" to 'ጸ', "ny" to 'ኘ', "gn" to 'ኘ',
            "zh" to 'ዠ', "kh" to 'ኸ', "ph" to 'ፈ', "th" to 'ጠ',
            "h" to 'ሀ', "l" to 'ለ', "m" to 'መ', "r" to 'ረ', "s" to 'ሰ',
            "q" to 'ቀ', "b" to 'በ', "t" to 'ተ', "n" to 'ነ', "k" to 'ከ',
            "w" to 'ወ', "z" to 'ዘ', "y" to 'የ', "d" to 'ደ', "j" to 'ጀ',
            "g" to 'ገ', "f" to 'ፈ', "p" to 'ፐ', "v" to 'ቨ',
        )
        val out = StringBuilder()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch.isDigit()) {
                i++
                continue
            }
            if (ch == ' ') {
                out.append(' ')
                i++
                continue
            }
            var consonant: Char? = null
            var consumed = 0
            for ((text, fidel) in consonants) {
                if (input.startsWith(text, i)) {
                    consonant = fidel
                    consumed = text.length
                    break
                }
            }
            if (consonant == null) {
                if (ch in VOWELS) {
                    out.append(vowelRow('አ', vowelOrder(ch)))
                }
                i++
                continue
            }
            i += consumed
            var order = 5 // sixth order: bare consonant
            if (i < input.length) {
                val v = input[i]
                if (v in VOWELS) {
                    order = vowelOrder(v)
                    i++
                }
            }
            out.append(vowelRow(consonant, order))
        }
        return out.toString().trim()
    }

    private fun vowelOrder(ch: Char): Int = when (ch) {
        'e' -> 0
        'u' -> 1
        'i' -> 2
        'a' -> 3
        'é', 'ë' -> 4
        'o' -> 6
        else -> 5
    }

    private fun vowelRow(base: Char, order: Int): Char =
        (base.code + order.coerceIn(0, 6)).toChar()

    private val PREFIXES = listOf(
        "አልተ", "ያልተ", "ስለ", "ወደ", "እንዲ", "እንደ", "እየ", "ሲ", "ተ", "አስተ",
        "አስ", "አል", "አላ", "በ", "ከ", "ለ", "እን", "ይ", "ት", "ን", "እ", "አ", "ማ",
        "ም", "የ", "ስ", "ማ", "ብ",
    )
    private val SUFFIXES = listOf(
        "አችሁ", "ኣችሁ", "ናችሁ", "ዎች", "ኦች", "ናቸው", "ናት", "ነው", "ስ", "ሽ", "ህ",
        "ሁ", "ች", "ን", "ም", "ው", "ዋ", "ዬ", "ና", "ኳ", "ይቱ", "ዎ", "ት", "ል",
        "ብኝ", "ልኝ", "ነት", "ነ", "ዎቹ", "ዋል", "ናል", "አል", "ላቸው", "ላት",
    )

    /** Affix-stripped lookup candidates, ordered from most to least plausible. */
    fun morphologyCandidates(input: String): List<String> {
        if (input.isEmpty()) return emptyList()
        val seen = LinkedHashSet<String>()
        fun strip(current: String, depth: Int) {
            if (depth > 2) return
            for (suffix in SUFFIXES) {
                if (current.length > suffix.length + 1 && current.endsWith(suffix)) {
                    val next = current.dropLast(suffix.length)
                    if (seen.add(next)) strip(next, depth + 1)
                }
            }
            for (prefix in PREFIXES) {
                if (current.length > prefix.length + 1 && current.startsWith(prefix)) {
                    val next = current.removePrefix(prefix)
                    if (seen.add(next)) strip(next, depth + 1)
                }
            }
        }
        strip(input, 0)
        seen.remove(input)
        return seen.toList()
    }

    fun boundedLevenshtein(a: String, b: String, max: Int = 2): Int {
        if (a == b) return 0
        if (kotlin.math.abs(a.length - b.length) > max) return max + 1
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in 1..a.length) {
            current[0] = i
            var rowMin = current[0]
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(
                    previous[j] + 1,
                    current[j - 1] + 1,
                    previous[j - 1] + cost,
                )
                if (current[j] < rowMin) rowMin = current[j]
            }
            if (rowMin > max) return max + 1
            val tmp = previous
            previous = current
            current = tmp
        }
        return previous[b.length]
    }

    fun highlightLatin(input: String): String =
        Normalizer.normalize(input, Normalizer.Form.NFC).lowercase(Locale.ROOT)

    fun isAmharic(text: String): Boolean = text.any { it in '\u1200'..'\u137F' }
}
