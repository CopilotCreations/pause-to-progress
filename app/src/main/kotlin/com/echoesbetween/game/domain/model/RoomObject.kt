package com.echoesbetween.game.domain.model

/**
 * Represents an object within a room that can change during lifecycle transitions.
 */
data class RoomObject(
    val id: String,
    val type: ObjectType,
    val positionX: Float,
    val positionY: Float,
    val color: ObjectColor,
    val isVisible: Boolean = true,
    val rotation: Float = 0f,
    val scale: Float = 1f
) {
    fun getAccessibilityDescription(): String {
        return "${color.displayName} ${type.displayName}"
    }
}

enum class ObjectType(val displayName: String, val icon: String) {
    LAMP("Lamp", "💡"),
    BOOK("Book", "📚"),
    CLOCK("Clock", "🕐"),
    PLANT("Plant", "🌿"),
    PHOTO("Photo Frame", "🖼️"),
    VASE("Vase", "🏺"),
    CHAIR("Chair", "🪑"),
    TABLE("Table", "🪵"),
    MIRROR("Mirror", "🪞"),
    CANDLE("Candle", "🕯️")
}

enum class ObjectColor(val displayName: String, val hexValue: Long) {
    RED("Red", 0xFFE57373),
    BLUE("Blue", 0xFF64B5F6),
    GREEN("Green", 0xFF81C784),
    YELLOW("Yellow", 0xFFFFF176),
    PURPLE("Purple", 0xFFB39DDB),
    ORANGE("Orange", 0xFFFFB74D),
    PINK("Pink", 0xFFF48FB1),
    CYAN("Cyan", 0xFF4DD0E1)
}
