package com.recruitsfabric.entity

enum class FollowState(val id: Int) {
    WANDER(0),
    FOLLOW(1),
    HOLD_POSITION(2),
    BACK_TO_POS(3);

    companion object {
        fun fromId(id: Int): FollowState = entries.getOrElse(id) { FOLLOW }
    }
}
