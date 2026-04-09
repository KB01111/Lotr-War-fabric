package com.recruitsfabric.entity

import net.minecraft.world.SimpleContainer

class RecruitInventory(val owner: AbstractRecruitEntity) : SimpleContainer(SIZE) {

    /** Called by SimpleContainer whenever any slot changes. */
    override fun setChanged() {
        super.setChanged()
        owner.onInventoryChanged()
    }

    companion object {
        const val SIZE = 15
        const val SLOT_HEAD = 0
        const val SLOT_CHEST = 1
        const val SLOT_LEGS = 2
        const val SLOT_FEET = 3
        const val SLOT_OFFHAND = 4
        const val SLOT_MAINHAND = 5
        // Slots 6-14: general inventory (food, potions, etc.)
        const val GENERAL_START = 6
        const val GENERAL_END = 14
    }
}
