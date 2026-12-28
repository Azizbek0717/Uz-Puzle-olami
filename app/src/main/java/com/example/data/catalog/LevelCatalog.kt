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

    private val natureQueries = listOf(
        "golden mountain lake reflection landscape",
        "cherry blossom sakura valley Japan",
        "aurora borealis forest night",
        "waterfall tropical blue river",
        "autumn maple forest park colorful",
        "ocean sunset golden beach waves",
        "lavender field Provence sunrise",
        "misty pine forest mountains",
        "desert oasis palm trees dunes",
        "snowy Alps mountain peak",
        "emerald canyon river landscape",
        "tropical palm beach turquoise",
        "twilight lake reflection mountains",
        "sunflower field bright sky",
        "volcano sunrise lava mountain",
        "winter snowy forest sunlight",
        "spring tulip field Netherlands",
        "coral reef underwater colorful fish",
        "bamboo forest Kyoto Japan",
        "starry night mountain lake milky way",
    )

    private val cosmosQueries = listOf(
        "Saturn rings Cassini",
        "spiral galaxy Hubble",
        "total solar eclipse corona",
        "meteor shower night sky",
        "nebula stars Hubble",
        "Orion nebula James Webb",
        "full moon craters",
        "comet night sky tail",
        "Mars surface sunrise rover",
        "Carina nebula JWST",
        "Pleiades star cluster",
        "asteroid belt spacecraft",
        "supernova remnant Hubble",
        "Europa icy moon Jupiter",
        "space shuttle Earth orbit",
        "Milky Way galaxy night",
        "Ring nebula Hubble",
        "Horsehead nebula",
        "black hole accretion disk",
        "deep field galaxies JWST",
    )

    private val cartoonQueries = listOf(
        "colorful mushroom garden sculpture",
        "hot air balloons festival sky",
        "Neuschwanstein fairytale castle",
        "rocket launch colorful painting",
        "rainbow tropical island ocean",
        "treehouse forest fairytale",
        "yellow submarine colorful art",
        "Burano colorful pastel houses",
        "dragon lantern festival colorful",
        "tall ship sailing sunset",
        "colorful bakery pastries cakes",
        "snowy log cabin christmas lights",
        "Tokyo neon lights night",
        "autumn pumpkin harvest colorful",
        "mossy fairytale forest sunlight",
        "crescent moon night reflection",
        "vintage toy train colorful",
        "stargazing silhouette night sky",
        "Mont Saint Michel sunset ocean",
        "Keukenhof flower garden colorful",
    )

    private val animalQueries = listOf(
        "fluffy kitten blue eyes",
        "snowy owl wildlife photo",
        "red fox sunset wildlife",
        "koi fish pond colorful",
        "monarch butterfly flower closeup",
        "red deer forest morning",
        "peacock feathers closeup",
        "gray wolf snow portrait",
        "humpback whale ocean breach",
        "pink flamingos lake reflection",
        "giant panda bamboo eating",
        "African lion portrait golden hour",
        "scarlet macaw parrot colorful",
        "emperor penguins Antarctica ice",
        "hummingbird flying flower",
        "bottlenose dolphins jumping ocean",
        "honeybee sunflower macro",
        "European hedgehog autumn leaves",
        "black panther leopard portrait",
        "giraffes savanna sunset Kenya",
    )

    private val worldQueries = listOf(
        "Eiffel Tower sunset Paris",
        "Lisbon yellow tram street",
        "colorful French macarons",
        "Chureito pagoda Mount Fuji",
        "Santorini blue domes Greece",
        "Venice Grand Canal morning",
        "lighthouse ocean sunset storm",
        "Great Pyramids Giza sunset",
        "rose window stained glass cathedral",
        "Registan Samarkand blue dome",
        "Cappadocia hot air balloons Turkey",
        "Tower Bridge London twilight",
        "Guanajuato colorful houses Mexico",
        "Kinderdijk windmills Netherlands",
        "skyline skyscrapers night lights",
        "Taj Mahal golden sunrise",
        "Uzbek silk carpet pattern",
        "colorful floral mosaic art",
        "Big Ben clock tower sunset",
        "sky lantern festival night",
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
            val photoQuery = when (category) {
                PuzzleCategory.NATURE -> natureQueries[variantIndex]
                PuzzleCategory.COSMOS -> cosmosQueries[variantIndex]
                PuzzleCategory.CARTOON -> cartoonQueries[variantIndex]
                PuzzleCategory.ANIMALS -> animalQueries[variantIndex]
                PuzzleCategory.WORLD -> worldQueries[variantIndex]
            }

            // Flagship bundled assets for levels 1..4 + niece photo on level 5
            // Levels 6..100 load genuine real photographs from NASA & Wikimedia Commons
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
                    photoQuery = photoQuery,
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
