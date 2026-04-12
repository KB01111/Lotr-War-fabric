package com.recruitsfabric.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import kotlin.math.sqrt

class BowmanEntity(type: EntityType<out BowmanEntity>, level: Level) :
    AbstractRecruitEntity(type, level), RangedAttackMob {

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.05, true))
    }

    override fun defaultRangedMode(): Boolean = true

    override fun canUseRangedCombat(): Boolean = true

    override fun rangedAttackInterval(): Int = 26

    override fun rangedAttackRange(): Double = 18.0

    override fun applyDefaultLoadout() {
        ensureSlotItem(RecruitInventory.SLOT_MAINHAND, ItemStack(Items.BOW))
        ensureSlotItem(RecruitInventory.SLOT_CHEST, ItemStack(Items.LEATHER_CHESTPLATE))
    }

    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        val level = level()
        if (level.isClientSide) return
        val hand = ProjectileUtil.getWeaponHoldingHand(this, Items.BOW)
        val bow = getItemInHand(hand)
        val arrow = ProjectileUtil.getMobArrow(this, bow, distanceFactor, ItemStack(Items.ARROW))
        val dx = target.x - x
        val dy = target.eyeY - (y + eyeHeight)
        val dz = target.z - z
        val dist = sqrt(dx * dx + dz * dz)
        arrow.shoot(dx, dy + dist * 0.2, dz, 1.6f, 12f)
        level.addFreshEntity(arrow)
    }

    companion object {
        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 1.0)
    }
}
