package com.recruitsfabric.entity

enum class AggroState(val id: Int) {
    PASSIVE(0),
    NEUTRAL(1),
    AGGRESSIVE(2),
    RAID(3);

    companion object {
        fun fromId(id: Int): AggroState = entries.getOrElse(id) { NEUTRAL }
    }
}
