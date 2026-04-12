package com.recruitsfabric.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level

class RecruitShieldmanEntity(type: EntityType<out RecruitShieldmanEntity>, level: Level) : AbstractRecruitEntity(type, level) {

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, true))
    }

    override fun defaultDefensiveMode(): Boolean = true

    override fun canUseShieldWall(): Boolean = true

    override fun applyDefaultLoadout() {
        ensureSlotItem(RecruitInventory.SLOT_MAINHAND, ItemStack(Items.IRON_SWORD))
        ensureSlotItem(RecruitInventory.SLOT_OFFHAND, ItemStack(Items.SHIELD))
        ensureSlotItem(RecruitInventory.SLOT_CHEST, ItemStack(Items.CHAINMAIL_CHESTPLATE))
    }

    companion object {
        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
    }
}
