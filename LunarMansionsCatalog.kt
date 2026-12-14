package com.example.data

data class LunarMansionInfo(
  val index: Int, // 1..28
  val arabicName: String,
  val transliteration: String,
  val englishTitle: String,
  val startDegree: Double,
  val endDegree: Double,
  val siderealSign: String,
  val element: String,
  val traditionalNote: String,
)

object LunarMansionsCatalog {
  private const val SPAN = 360.0 / 28.0

  private fun mansion(
    idx: Int,
    arabic: String,
    translit: String,
    title: String,
    sign: String,
    element: String,
    note: String,
  ): LunarMansionInfo = LunarMansionInfo(
    index = idx,
    arabicName = arabic,
    transliteration = translit,
    englishTitle = title,
    startDegree = (idx - 1) * SPAN,
    endDegree = idx * SPAN,
    siderealSign = sign,
    element = element,
    traditionalNote = note,
  )

  val allMansions: List<LunarMansionInfo> = listOf(
    mansion(1, "الشرطين", "Ash-Sharatain", "The Two Signs (Horns of Aries)", "Aries", "Fire", "Initiation, journeys, energy and swift beginnings."),
    mansion(2, "البطين", "Al-Butain", "The Little Belly", "Aries", "Earth", "Discovery, hidden matters, digging and grounding."),
    mansion(3, "الثريا", "Ath-Thurayya", "The Pleiades", "Aries / Taurus", "Air", "Blessing, study, craftsmanship, illumination."),
    mansion(4, "الدبران", "Ad-Dabaran", "The Follower (Aldebaran)", "Taurus", "Water", "Steadfastness, endurance, careful reflection."),
    mansion(5, "الهقعة", "Al-Haq'ah", "The White Spot", "Taurus / Gemini", "Fire", "Learning, travel, clarity of intellect."),
    mansion(6, "الهنعة", "Al-Han'ah", "The Brand Mark", "Gemini", "Earth", "Harmony, alliances, trade and agreements."),
    mansion(7, "الذراع", "Adh-Dhira'", "The Outstretched Arm", "Gemini / Cancer", "Air", "Growth, mercy, abundance and hospitality."),
    mansion(8, "النثرة", "An-Nathrah", "The Gap / Crib", "Cancer", "Water", "Protection, family unity, inward peace."),
    mansion(9, "الطرف", "At-Tarf", "The Glance", "Cancer / Leo", "Fire", "Vigilance, restraint, disciplined focus."),
    mansion(10, "الجبهة", "Al-Jabhah", "The Forehead of the Lion", "Leo", "Earth", "Nobility, leadership, courage and healing."),
    mansion(11, "الزبرة", "Az-Zubrah", "The Mane", "Leo", "Air", "Dignity, expansion, commerce and honour."),
    mansion(12, "الصرفة", "As-Sarfah", "The Changer", "Leo / Virgo", "Water", "Transition of seasons, charity and cultivation."),
    mansion(13, "العواء", "Al-'Awwa", "The Barker / Wing", "Virgo", "Fire", "Benevolence, speech, travel and teaching."),
    mansion(14, "السماك", "As-Simak", "The Unarmed (Spica)", "Virgo / Libra", "Earth", "Elevation, justice, clarity and harvest."),
    mansion(15, "الغفر", "Al-Ghafr", "The Covering", "Libra", "Air", "Mercy, reconciliation, seeking forgiveness."),
    mansion(16, "الزبانى", "Az-Zubana", "The Claws", "Libra / Scorpio", "Water", "Balance, careful weighing, release of excess."),
    mansion(17, "الإكليل", "Al-Iklil", "The Crown", "Scorpio", "Fire", "Fortitude, honour, enduring commitment."),
    mansion(18, "القلب", "Al-Qalb", "The Heart (Antares)", "Scorpio", "Earth", "Sincerity, courage, inner purification."),
    mansion(19, "الشولة", "Ash-Shawlah", "The Raised Tail", "Scorpio / Sagittarius", "Air", "Determination, resolution, spiritual effort."),
    mansion(20, "النعائم", "An-Na'a'im", "The Ostriches", "Sagittarius", "Water", "Swiftness, gatherings, harmony in motion."),
    mansion(21, "البلدة", "Al-Baldah", "The City / Vacant Space", "Sagittarius / Capricorn", "Fire", "Stability, building, foundations and patience."),
    mansion(22, "سعد الذابح", "Sa'd adh-Dhabih", "Luck of the Slaughterer", "Capricorn", "Earth", "Healing, release, quiet perseverance."),
    mansion(23, "سعد بلع", "Sa'd Bula'", "Luck of the Swallower", "Capricorn / Aquarius", "Air", "Recovery, insight, overcoming obstacles."),
    mansion(24, "سعد السعود", "Sa'd as-Su'ud", "Luck of Lucks", "Aquarius", "Water", "Auspiciousness, joy, warmth and flourishing."),
    mansion(25, "سعد الأخبية", "Sa'd al-Akhbiyah", "Luck of the Tents", "Aquarius / Pisces", "Fire", "Protection of home, renewal, inner shelter."),
    mansion(26, "الفرغ المقدم", "Al-Fargh al-Muqaddam", "The First Spout", "Pisces", "Earth", "Compassion, charity, flowing grace."),
    mansion(27, "الفرغ المؤخر", "Al-Fargh al-Mu'akhkhar", "The Second Spout", "Pisces", "Air", "Completion, wisdom, fruitful reflection."),
    mansion(28, "الرشاء", "Ar-Risha'", "The Cord (Batn al-Hut)", "Pisces", "Water", "Unity, spiritual closure, preparation for renewal."),
  )

  fun getByIndex(index: Int): LunarMansionInfo =
    allMansions.getOrElse((index - 1).coerceIn(0, 27)) { allMansions.first() }
}
