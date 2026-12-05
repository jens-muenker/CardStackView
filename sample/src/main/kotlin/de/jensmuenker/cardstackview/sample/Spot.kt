package de.jensmuenker.cardstackview.sample

import androidx.compose.ui.graphics.Color

data class Spot(
    val id: Long,
    val name: String,
    val city: String,
    val color: Color,
)

fun sampleSpots(): List<Spot> =
    listOf(
        Spot(1, "Yasaka Shrine", "Kyoto", Color(0xFFE57373)),
        Spot(2, "Fushimi Inari", "Kyoto", Color(0xFFBA68C8)),
        Spot(3, "Bamboo Forest", "Kyoto", Color(0xFF64B5F6)),
        Spot(4, "Brooklyn Bridge", "New York", Color(0xFF4DB6AC)),
        Spot(5, "Empire State Building", "New York", Color(0xFFFFB74D)),
        Spot(6, "The Statue of Liberty", "New York", Color(0xFFA1887F)),
        Spot(7, "Louvre Museum", "Paris", Color(0xFF90A4AE)),
        Spot(8, "Eiffel Tower", "Paris", Color(0xFF81C784)),
    )
