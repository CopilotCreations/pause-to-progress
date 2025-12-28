package com.echoesbetween.game.domain.model

/**
 * Represents a change that occurred to the room during a lifecycle transition.
 */
sealed class RoomChange {
    abstract val objectId: String
    abstract fun getDescription(): String
    
    data class ObjectAdded(
        override val objectId: String,
        val objectType: ObjectType,
        val color: ObjectColor
    ) : RoomChange() {
        override fun getDescription(): String = 
            "A ${color.displayName} ${objectType.displayName} appeared"
    }
    
    data class ObjectRemoved(
        override val objectId: String,
        val objectType: ObjectType,
        val color: ObjectColor
    ) : RoomChange() {
        override fun getDescription(): String = 
            "The ${color.displayName} ${objectType.displayName} disappeared"
    }
    
    data class ObjectMoved(
        override val objectId: String,
        val objectType: ObjectType,
        val fromX: Float,
        val fromY: Float,
        val toX: Float,
        val toY: Float
    ) : RoomChange() {
        override fun getDescription(): String = 
            "The ${objectType.displayName} moved to a different position"
    }
    
    data class ColorChanged(
        override val objectId: String,
        val objectType: ObjectType,
        val fromColor: ObjectColor,
        val toColor: ObjectColor
    ) : RoomChange() {
        override fun getDescription(): String = 
            "The ${objectType.displayName} changed from ${fromColor.displayName} to ${toColor.displayName}"
    }
    
    data class RotationChanged(
        override val objectId: String,
        val objectType: ObjectType,
        val fromRotation: Float,
        val toRotation: Float
    ) : RoomChange() {
        override fun getDescription(): String = 
            "The ${objectType.displayName} rotated"
    }
    
    data class VisibilityChanged(
        override val objectId: String,
        val objectType: ObjectType,
        val isNowVisible: Boolean
    ) : RoomChange() {
        override fun getDescription(): String = 
            if (isNowVisible) "The ${objectType.displayName} appeared"
            else "The ${objectType.displayName} faded away"
    }
}

/**
 * Types of changes that can occur.
 */
enum class ChangeType {
    ADD,
    REMOVE,
    MOVE,
    COLOR,
    ROTATE,
    VISIBILITY
}
