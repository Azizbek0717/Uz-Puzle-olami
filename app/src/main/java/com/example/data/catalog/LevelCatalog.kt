package com.example.data.catalog

import com.example.R
import com.example.data.model.DifficultyTier
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleLevel

object LevelCatalog {

    private val natureTitles = listOf(
        "Oltin tog' ko'li",
        "Sakura vodiysi",
        "Qutb yog'dusi o'rmoni",
        "Moviy sharshara",
        "Kuzgi zarang bog'i",
        "Okean quyosh botishi",
        "Lavanda dalalari",
        "Tumanli archazor",
        "Sahro vohasi",
        "Qorli Alp cho'qqisi",
        "Zumrad daryo kanyoni",
        "Tropik palmalar sohil",
        "Shafaq ko'li",
        "Kungaboqar dalasi",
        "Vulkan tongi",
        "Qishki kumush o'rmon",
        "Bahoriy lola vodiysi",
        "Koral dengiz bog'i",
        "Bambuk bog'i shabadasi",
        "Yulduzli tog' laguna",
    )

    private val cosmosTitles = listOf(
        "Halqali gigant sayyora",
        "Binafsha spiral galaktika",
        "Quyosh tutilishi toji",
        "Yulduzlar yomg'iri",
        "Qo'sh quyosh ufqida",
        "Olovli nebula buluti",
        "Oy kraterlari kechasi",
        "Kometalar raqsi",
        "Qizil sayyora shafaqi",
        "Kosmik portal nuri",
        "Moviy yulduz turkumi",
        "Asteroid halqasi",
        "Oltin supernova",
        "Muzli oy vodiysi",
        "Chuqur fazo kemasi",
        "Somon yo'li ko'prigi",
        "Kristall asteroid",
        "Zumrad tumanlik",
        "Qora tuynuk gardishi",
        "Galaktika sirlari",
    )

    private val cartoonTitles = listOf(
        "Bulutdagi qo'ziqorin qishloq",
        "Havo sharlari bayrami",
        "Sehrli shirinlik qal'asi",
        "Kulgili raketa parvozi",
        "Kamalak oroli",
        "Ertakdagi daraxt uy",
        "Suv osti kemachasi",
        "Muzqaymoq shaharchasi",
        "Do'stona ajdaho bog'i",
        "Uchar kema sayohati",
        "Shirin choyxona",
        "Qishki Santa uychasi",
        "Yorqin robot shahri",
        "Sehrli qovoq karvoni",
        "O'rmon farishtalari",
        "Oy ustidagi uycha",
        "O'yinchoq poezd yo'li",
        "Yulduz teruvchi bola",
        "Tushdagi dengiz qal'asi",
        "Quyoshli bog' festivali",
    )

    private val animalTitles = listOf(
        "Moviy ko'zli mushukcha",
        "Oq qor boyo'g'lisi",
        "Shafaqdagi tulki",
        "Nilufar koi baliqlari",
        "Oltin kapalak parvozi",
        "Nurli o'rmon kiyigi",
        "Tovus patlari jilosi",
        "Yulduzli bo'ri qo'shig'i",
        "Ko'k kit okeani",
        "Pushti flamingo ko'li",
        "Bambukdagi panda",
        "Tog' sherining nigohi",
        "Rangli to'ti qush",
        "Muzdagi pingvinlar",
        "Bahoriy kolibri",
        "Yugurayotgan delfinlar",
        "Oltin asalari bog'i",
        "Kuzgi tipratikan",
        "Qora pantera soya",
        "Savanna jirafalari",
    )

    private val worldTitles = listOf(
        "Parij minorasi shafaqi",
        "Sariq tramvay ko'chasi",
        "Rangli makaron savati",
        "Yaponiya qizil pagodasi",
        "Santorini oq uylari",
        "Venetsiya kanali tongi",
        "Dengiz mayoqi bo'roni",
        "Misr ehromlari quyoshi",
        "Vitraj quyosh mandalasi",
        "Samarqand moviy gumbazi",
        "Kapadokiya sharlari",
        "London qizil ko'prigi",
        "Meksika rangli uylari",
        "Gollandiya tegirmonlari",
        "Tungi osmono'par shahar",
        "Oltin gumbazli saroy",
        "Sharqona gilam naqshi",
        "Mozaika gul san'ati",
        "Qadimiy soat minorasi",
        "Yorug'lik festivali",
    )

    private val categoryOrder = listOf(
        PuzzleCategory.NATURE,
        PuzzleCategory.ANIMALS,
        PuzzleCategory.CARTOON,
        PuzzleCategory.COSMOS,
        PuzzleCategory.WORLD,
    )

    val levels: List<PuzzleLevel> by lazy {
        val result = ArrayList<PuzzleLevel>(100)
        for (levelId in 1..100) {
            val category = categoryOrder[(levelId - 1) % 5]
            val variantIndex = (levelId - 1) / 5 // 0..19 per category

            val (rows, cols, difficulty, rotation) = difficultyForLevel(levelId)
            val title = if (levelId == 5) {
                "Atirgulli qizaloq"
            } else {
                when (category) {
                    PuzzleCategory.NATURE -> natureTitles[variantIndex]
                    PuzzleCategory.COSMOS -> cosmosTitles[variantIndex]
                    PuzzleCategory.CARTOON -> cartoonTitles[variantIndex]
                    PuzzleCategory.ANIMALS -> animalTitles[variantIndex]
                    PuzzleCategory.WORLD -> worldTitles[variantIndex]
                }
            }

            // Flagship photorealistic/3D generated assets for levels 1..4 + niece photo on level 5
            val bundledRes = when (levelId) {
                1 -> R.drawable.img_puzzle_nature
                2 -> R.drawable.img_puzzle_animals
                3 -> R.drawable.img_puzzle_cartoon
                4 -> R.drawable.img_puzzle_cosmos
                5 -> R.drawable.img_puzzle_niece
                else -> null
            }

            val pieceCount = rows * cols
            val rewardCoins = 20 + (levelId * 3) + if (rotation) 35 else 0
            val parSeconds = (pieceCount * (if (rotation) 7 else 4)).coerceAtLeast(35)

            result.add(
                PuzzleLevel(
                    id = levelId,
                    title = title,
                    category = category,
                    difficulty = difficulty,
                    rows = rows,
                    cols = cols,
                    rotationEnabled = rotation,
                    seed = (levelId * 7919L + category.ordinal * 3571L + 131L),
                    variantIndex = variantIndex,
                    bundledDrawableRes = bundledRes,
                    rewardCoins = rewardCoins,
                    parSeconds = parSeconds,
                )
            )
        }
        result
    }

    fun getLevel(id: Int): PuzzleLevel = levels.firstOrNull { it.id == id } ?: levels.first()

    fun getByCategory(category: PuzzleCategory?): List<PuzzleLevel> =
        if (category == null) levels else levels.filter { it.category == category }

    private data class LevelSpec(
        val rows: Int,
        val cols: Int,
        val tier: DifficultyTier,
        val rotation: Boolean,
    )

    private fun difficultyForLevel(id: Int): LevelSpec = when {
        id <= 5 -> LevelSpec(3, 3, DifficultyTier.EASY, false)          // 9 pieces
        id <= 10 -> LevelSpec(4, 4, DifficultyTier.EASY, false)         // 16 pieces
        id <= 18 -> LevelSpec(5, 5, DifficultyTier.EASY, false)         // 25 pieces
        id <= 28 -> LevelSpec(6, 6, DifficultyTier.MEDIUM, false)       // 36 pieces
        id <= 38 -> LevelSpec(7, 7, DifficultyTier.MEDIUM, false)       // 49 pieces
        id <= 48 -> LevelSpec(8, 8, DifficultyTier.MEDIUM, false)       // 64 pieces
        id <= 58 -> LevelSpec(9, 9, DifficultyTier.HARD, false)         // 81 pieces
        id <= 68 -> LevelSpec(9, 9, DifficultyTier.HARD, true)          // 81 + rotation
        id <= 76 -> LevelSpec(10, 10, DifficultyTier.EXPERT, true)      // 100 + rotation
        id <= 84 -> LevelSpec(11, 11, DifficultyTier.EXPERT, true)      // 121 + rotation
        id <= 90 -> LevelSpec(12, 12, DifficultyTier.LEGEND, true)      // 144 + rotation
        id <= 94 -> LevelSpec(13, 13, DifficultyTier.LEGEND, true)      // 169 + rotation
        id <= 99 -> LevelSpec(14, 14, DifficultyTier.LEGEND, true)      // 196 + rotation
        else -> LevelSpec(10, 20, DifficultyTier.LEGEND, true)          // 200 + rotation (widescreen)
    }
}
