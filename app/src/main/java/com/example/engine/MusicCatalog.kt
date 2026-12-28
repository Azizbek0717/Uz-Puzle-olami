package com.example.engine

import com.example.data.model.PuzzleCategory

enum class InstrumentTimbre {
    HARPSICHORD,
    RHODES_PAD,
    COSMIC_PAD,
    CRYSTAL_HARP,
    MUSIC_BOX,
    MARIMBA,
    WARM_PLUCK,
    SOFT_FLUTE,
    CAFE_WALTZ,
    EASTERN_OUD,
}

data class MusicTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: PuzzleCategory,
    val bpm: Int,
    val beatsPerBar: Int,
    val timbre: InstrumentTimbre,
    // Each chord is a list of MIDI note numbers (bass + triad/7th)
    val chords: List<IntArray>,
    // Melody pattern in MIDI notes (-1 = rest), looped across steps (2 steps per beat)
    val melody: IntArray,
    // Arpeggio index pattern picking notes from the active chord (-1 = rest)
    val arpPattern: IntArray,
)

object MusicCatalog {

    val tracks: List<MusicTrack> = listOf(
        // 1. Nature — Nostalgic baroque harpsichord waltz (Golden Brown style mood)
        MusicTrack(
            id = "golden_waltz",
            title = "Oltin Kuz Valsi",
            subtitle = "Tabiat • Golden Brown uslubida",
            category = PuzzleCategory.NATURE,
            bpm = 132,
            beatsPerBar = 3,
            timbre = InstrumentTimbre.HARPSICHORD,
            chords = listOf(
                intArrayOf(54, 57, 61, 66), // F#m
                intArrayOf(50, 54, 57, 62), // D
                intArrayOf(52, 56, 59, 64), // E
                intArrayOf(49, 52, 57, 61), // A/C#
                intArrayOf(54, 57, 61, 66), // F#m
                intArrayOf(50, 54, 57, 62), // D
                intArrayOf(52, 56, 59, 64), // E
                intArrayOf(54, 57, 61, 69), // F#m7
            ),
            melody = intArrayOf(
                66, -1, 69, -1, 73, 71,
                69, -1, 66, -1, 64, -1,
                68, -1, 71, -1, 73, 71,
                69, -1, 64, -1, 61, -1,
                66, -1, 69, -1, 73, 76,
                74, -1, 73, -1, 69, -1,
                71, -1, 68, -1, 64, 68,
                66, -1, -1, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1),
        ),
        // 2. Nature — Warm Lo-Fi Electric Piano
        MusicTrack(
            id = "morning_lofi",
            title = "Tonggi Yomg'ir Lofi",
            subtitle = "Tabiat • Issiq lo-fi pianino",
            category = PuzzleCategory.NATURE,
            bpm = 78,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.RHODES_PAD,
            chords = listOf(
                intArrayOf(53, 57, 60, 64), // Fmaj7
                intArrayOf(52, 55, 59, 62), // Em7
                intArrayOf(50, 53, 57, 60), // Dm7
                intArrayOf(48, 52, 55, 59), // Cmaj7
            ),
            melody = intArrayOf(
                72, -1, 71, -1, 69, -1, -1, 67,
                -1, 67, 69, -1, 64, -1, -1, -1,
                65, -1, 69, -1, 72, -1, 71, -1,
                67, -1, -1, 64, 67, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 2, 1, 3, 2, 1, 3, 2),
        ),
        // 3. Cosmos — Lush Galaxy Pad
        MusicTrack(
            id = "galaxy_dream",
            title = "Galaktika Orzusi",
            subtitle = "Kosmos • Koinot sint-pad",
            category = PuzzleCategory.COSMOS,
            bpm = 64,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.COSMIC_PAD,
            chords = listOf(
                intArrayOf(45, 52, 57, 60), // Am
                intArrayOf(41, 48, 53, 57), // F
                intArrayOf(48, 55, 60, 64), // C
                intArrayOf(43, 50, 55, 59), // G
            ),
            melody = intArrayOf(
                72, -1, -1, -1, 76, -1, -1, -1,
                74, -1, -1, 72, 69, -1, -1, -1,
                72, -1, -1, -1, 79, -1, -1, -1,
                76, -1, 74, -1, 71, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 3, 1, 2),
        ),
        // 4. Cosmos — Starlight Crystal Harp
        MusicTrack(
            id = "starlight_harp",
            title = "Yulduzlar Shabadasi",
            subtitle = "Kosmos • Kristall arfa",
            category = PuzzleCategory.COSMOS,
            bpm = 84,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.CRYSTAL_HARP,
            chords = listOf(
                intArrayOf(50, 57, 61, 66), // Dmaj7
                intArrayOf(47, 54, 57, 62), // Bm7
                intArrayOf(43, 50, 55, 59), // Gmaj7
                intArrayOf(45, 52, 57, 61), // A
            ),
            melody = intArrayOf(
                73, -1, 78, -1, 76, -1, 73, -1,
                74, -1, 71, -1, 69, -1, -1, -1,
                71, -1, 74, -1, 79, -1, 78, -1,
                76, -1, -1, 73, 73, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 1, 2, 3, 0),
        ),
        // 5. Cartoon — Cheerful Music Box
        MusicTrack(
            id = "playful_box",
            title = "Quvnoq Bolalik",
            subtitle = "Multfilm • Musiqiy quticha",
            category = PuzzleCategory.CARTOON,
            bpm = 112,
            beatsPerBar = 3,
            timbre = InstrumentTimbre.MUSIC_BOX,
            chords = listOf(
                intArrayOf(48, 52, 55, 60), // C
                intArrayOf(45, 48, 52, 57), // Am
                intArrayOf(53, 57, 60, 65), // F
                intArrayOf(55, 59, 62, 67), // G
            ),
            melody = intArrayOf(
                72, 76, 79, -1, 76, -1,
                72, 69, 72, -1, 76, -1,
                77, 76, 72, -1, 69, -1,
                74, 71, 67, -1, 71, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1),
        ),
        // 6. Cartoon — Fairy Garden Marimba
        MusicTrack(
            id = "fairy_garden",
            title = "Ertak Bog'i",
            subtitle = "Multfilm • Sehrli marimba",
            category = PuzzleCategory.CARTOON,
            bpm = 104,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.MARIMBA,
            chords = listOf(
                intArrayOf(43, 50, 55, 59), // G
                intArrayOf(40, 47, 52, 55), // Em
                intArrayOf(48, 52, 55, 60), // C
                intArrayOf(50, 54, 57, 62), // D
            ),
            melody = intArrayOf(
                67, -1, 71, 74, 79, -1, 74, -1,
                76, -1, 71, -1, 67, -1, -1, -1,
                72, 74, 76, -1, 72, -1, 67, -1,
                69, -1, 74, -1, 78, -1, 74, -1,
            ),
            arpPattern = intArrayOf(0, 2, 1, 3, 0, 2, 3, 1),
        ),
        // 7. Animals — Cozy Kitten Acoustic Pluck
        MusicTrack(
            id = "cozy_kitten",
            title = "Kechki Mushukcha",
            subtitle = "Hayvonlar • Mayin lo-fi gitara",
            category = PuzzleCategory.ANIMALS,
            bpm = 88,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.WARM_PLUCK,
            chords = listOf(
                intArrayOf(52, 55, 59, 64), // Em
                intArrayOf(48, 52, 55, 60), // C
                intArrayOf(43, 50, 55, 59), // G
                intArrayOf(50, 54, 57, 62), // D
            ),
            melody = intArrayOf(
                71, -1, 74, -1, 72, 71, 67, -1,
                67, -1, 72, -1, 71, -1, 64, -1,
                67, -1, 71, -1, 74, -1, 76, -1,
                74, -1, 71, -1, 69, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1, 0, 2),
        ),
        // 8. Animals — Forest Breath Flute
        MusicTrack(
            id = "forest_breath",
            title = "O'rmon Nafasi",
            subtitle = "Hayvonlar • Tabiat fleytasi",
            category = PuzzleCategory.ANIMALS,
            bpm = 72,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.SOFT_FLUTE,
            chords = listOf(
                intArrayOf(50, 57, 62, 65), // Dm
                intArrayOf(46, 53, 58, 62), // Bb
                intArrayOf(48, 55, 60, 64), // C
                intArrayOf(45, 52, 57, 62), // Asus4
            ),
            melody = intArrayOf(
                74, -1, -1, 72, 69, -1, 72, -1,
                74, -1, 77, -1, 74, -1, -1, -1,
                72, -1, 69, -1, 67, -1, 69, -1,
                65, -1, 69, -1, 69, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 1, 3, 2, 1, 2),
        ),
        // 9. World — Romantic Paris Twilight Waltz
        MusicTrack(
            id = "paris_twilight",
            title = "Parij Shafaqi",
            subtitle = "Dunyo • Romantik vals",
            category = PuzzleCategory.WORLD,
            bpm = 116,
            beatsPerBar = 3,
            timbre = InstrumentTimbre.CAFE_WALTZ,
            chords = listOf(
                intArrayOf(45, 52, 57, 60), // Am
                intArrayOf(50, 53, 57, 62), // Dm
                intArrayOf(52, 56, 59, 62), // E7
                intArrayOf(45, 52, 57, 60), // Am
            ),
            melody = intArrayOf(
                76, -1, 75, 76, 72, -1,
                69, -1, 74, 72, 71, -1,
                68, -1, 71, 74, 76, -1,
                72, -1, 69, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1),
        ),
        // 10. World — Samarkand Evening Eastern Oud (D Hijaz scale)
        MusicTrack(
            id = "samarkand_night",
            title = "Samarqand Oqshomi",
            subtitle = "Dunyo • Sharqona ud kuyi",
            category = PuzzleCategory.WORLD,
            bpm = 86,
            beatsPerBar = 4,
            timbre = InstrumentTimbre.EASTERN_OUD,
            chords = listOf(
                intArrayOf(50, 54, 57, 62), // D major
                intArrayOf(51, 55, 58, 63), // Eb (Hijaz tension)
                intArrayOf(50, 54, 57, 62), // D
                intArrayOf(48, 51, 55, 60), // Cm
            ),
            melody = intArrayOf(
                62, -1, 63, 66, 67, -1, 66, 63,
                62, -1, 67, -1, 69, -1, 67, -1,
                70, -1, 69, 67, 66, -1, 63, -1,
                62, -1, 66, -1, 62, -1, -1, -1,
            ),
            arpPattern = intArrayOf(0, 2, 1, 2, 3, 2, 1, 0),
        ),
    )

    fun getById(id: String): MusicTrack? = tracks.firstOrNull { it.id == id }

    fun defaultTrackForCategory(category: PuzzleCategory): MusicTrack =
        tracks.firstOrNull { it.category == category } ?: tracks.first()
}
