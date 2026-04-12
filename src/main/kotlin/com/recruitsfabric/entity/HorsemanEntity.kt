package com.recruitsfabric.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level

class HorsemanEntity(type: EntityType<out HorsemanEntity>, level: Level) : AbstractRecruitEntity(type, level) {

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.1, true))
    }

    override fun prefersMountedCombat(): Boolean = true

    override fun supportsMountCommands(): Boolean = true

    override fun followSpeed(): Double = 1.18

    override fun applyDefaultLoadout() {
        ensureSlotItem(RecruitInventory.SLOT_MAINHAND, ItemStack(Items.IRON_SWORD))
        ensureSlotItem(RecruitInventory.SLOT_CHEST, ItemStack(Items.IRON_CHESTPLATE))
    }

    companion object {
        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
    }
}
