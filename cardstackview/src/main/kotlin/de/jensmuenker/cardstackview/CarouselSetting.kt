package de.jensmuenker.cardstackview

public enum class CarouselOrientation {
    Vertical,
    Horizontal,
}

/** Settings for [CardStackStyle.Carousel]. */
public data class CarouselSetting(
    val orientation: CarouselOrientation = CarouselOrientation.Vertical,
    val scaleMultiplier: Float = 0.15f,
    val minScale: Float = 0.6f,
    val tiltAngle: Float = 8f,
) {
    init {
        require(scaleMultiplier >= 0f) { "scaleMultiplier must be greater than or equal to 0." }
        require(minScale in 0f..1f) { "minScale must be between 0.0 and 1.0." }
        require(tiltAngle in 0f..90f) { "tiltAngle must be within 0 - 90 degrees." }
    }
}
