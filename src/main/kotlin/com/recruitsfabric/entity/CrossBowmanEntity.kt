package com.recruitsfabric.entity

import com.recruitsfabric.entity.goal.RecruitCrossbowAttackGoal
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.monster.CrossbowAttackMob
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import kotlin.math.sqrt

class CrossBowmanEntity(type: EntityType<out CrossBowmanEntity>, level: Level) :
    AbstractRecruitEntity(type, level), CrossbowAttackMob {

    init {
        rangedMode = true
    }

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(2, RecruitCrossbowAttackGoal(this, 1.0, 15.0f))
        goalSelector.addGoal(3, MeleeAttackGoal(this, 1.05, true))
    }

    override fun defaultRangedMode(): Boolean = true

    override fun canUseRangedCombat(): Boolean = true

    override fun rangedAttackInterval(): Int = 34

    override fun rangedAttackRange(): Double = 20.0

    override fun applyDefaultLoadout() {
        ensureSlotItem(RecruitInventory.SLOT_MAINHAND, ItemStack(Items.CROSSBOW))
        ensureSlotItem(RecruitInventory.SLOT_CHEST, ItemStack(Items.LEATHER_CHESTPLATE))
    }

    // CrossbowAttackMob interface
    override fun setChargingCrossbow(charging: Boolean) {
        entityData.set(DATA_CHARGING, charging)
    }

    override fun onCrossbowAttackPerformed() {
        setChargingCrossbow(false)
    }

    // RangedAttackMob (inherited via CrossbowAttackMob)
    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        val level = level()
        if (level.isClientSide || !RecruitBehaviorRules.shouldUseRangedAttack(rangedMode, isHolding(Items.CROSSBOW))) return
        val hand = ProjectileUtil.getWeaponHoldingHand(this, Items.CROSSBOW)
        val crossbow = getItemInHand(hand)
        val arrow = ProjectileUtil.getMobArrow(this, crossbow, distanceFactor, ItemStack(Items.ARROW))
        val dx = target.x - x
        val dy = target.eyeY - (y + eyeHeight)
        val dz = target.z - z
        val dist = sqrt(dx * dx + dz * dz)
        arrow.shoot(dx, dy + dist * 0.2, dz, 1.8f, 8f)
        level.addFreshEntity(arrow)
    }

    override fun supportsRangedCommands(): Boolean = true

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_CHARGING, false)
    }

    companion object {
        val DATA_CHARGING: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(CrossBowmanEntity::class.java, EntityDataSerializers.BOOLEAN)

        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.31)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ARMOR, 1.0)
    }
}
