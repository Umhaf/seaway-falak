package com.example.domain

data class AbjadLetterValue(
  val letter: Char,
  val value: Int,
)

data class AbjadResult(
  val originalArabic: String,
  val strippedArabic: String,
  val totalValue: Int,
  val letterBreakdown: List<AbjadLetterValue>,
  val alExcluded: Boolean,
)

object AbjadCalculator {
  // Standard Mashriqi Abjad Kabir values
  private val abjadMap: Map<Char, Int> = mapOf(
    'ا' to 1,
    'أ' to 1,
    'إ' to 1,
    'آ' to 1,
    'ٱ' to 1,
    'ء' to 1,
    'ب' to 2,
    'ج' to 3,
    'د' to 4,
    'ه' to 5,
    'ة' to 5,
    'و' to 6,
    'ؤ' to 6,
    'ز' to 7,
    'ح' to 8,
    'ط' to 9,
    'ي' to 10,
    'ى' to 10,
    'ئ' to 10,
    'ك' to 20,
    'ل' to 30,
    'م' to 40,
    'ن' to 50,
    'س' to 60,
    'ع' to 70,
    'ف' to 80,
    'ص' to 90,
    'ق' to 100,
    'ر' to 200,
    'ش' to 300,
    'ت' to 400,
    'ث' to 500,
    'خ' to 600,
    'ذ' to 700,
    'ض' to 800,
    'ظ' to 900,
    'غ' to 1000,
  )

  private val diacriticsAndNonLetters = setOf(
    '\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652',
    '\u0653', '\u0654', '\u0655', '\u0656', '\u0657', '\u0658', '\u0670', '\u0640',
  )

  /**
   * Removes Arabic diacritics (tashkeel/tatweel) and strips the definite article "ال"
   * (including "وال" -> "و") from words so Abjad calculation excludes "ال".
   */
  fun stripDiacriticsAndAl(arabic: String): Pair<String, Boolean> {
    val cleanBuilder = StringBuilder()
    for (ch in arabic) {
      if (ch in diacriticsAndNonLetters) continue
      if (ch == ' ' || ch in abjadMap) {
        cleanBuilder.append(ch)
      }
    }
    val words = cleanBuilder.toString().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    var excludedAnyAl = false
    val processedWords = words.map { word ->
      when {
        // Strip leading "ال" when the word has additional letters after it
        word.startsWith("ال") && word.length > 2 -> {
          excludedAnyAl = true
          word.substring(2)
        }
        // Strip "ال" after conjunction "و" (e.g., "والإكرام" -> "وإكرام")
        word.startsWith("وال") && word.length > 3 -> {
          excludedAnyAl = true
          "و" + word.substring(3)
        }
        // Handle bare Alef Wasla + Lam
        word.startsWith("ٱل") && word.length > 2 -> {
          excludedAnyAl = true
          word.substring(2)
        }
        else -> word
      }
    }
    return processedWords.joinToString(" ") to excludedAnyAl
  }

  fun calculate(arabic: String): AbjadResult {
    val (stripped, alExcluded) = stripDiacriticsAndAl(arabic)
    val breakdown = mutableListOf<AbjadLetterValue>()
    var sum = 0
    for (ch in stripped) {
      val value = abjadMap[ch]
      if (value != null) {
        breakdown.add(AbjadLetterValue(letter = ch, value = value))
        sum += value
      }
    }
    return AbjadResult(
      originalArabic = arabic,
      strippedArabic = stripped,
      totalValue = sum,
      letterBreakdown = breakdown,
      alExcluded = alExcluded,
    )
  }
}
