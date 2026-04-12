package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.CrossBowmanEntity
import com.recruitsfabric.entity.RecruitBehaviorRules
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.Items
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.projectile.ProjectileUtil
import java.util.EnumSet

class RecruitCrossbowAttackGoal(
    private val recruit: CrossBowmanEntity,
    private val speedModifier: Double,
    attackRadius: Float
) : Goal() {

    private enum class CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED
    }

    private val attackRadiusSqr = attackRadius * attackRadius
    private var seeTime = 0
    private var attackDelay = 0
    private var updatePathDelay = 0
    private var crossbowState = CrossbowState.UNCHARGED

    init {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK))
    }

    override fun canUse(): Boolean = isValidTarget()

    override fun canContinueToUse(): Boolean = isValidTarget() || recruit.isUsingItem

    override fun stop() {
        recruit.stopUsingItem()
        recruit.setChargingCrossbow(false)
        seeTime = 0
        attackDelay = 0
        updatePathDelay = 0
        crossbowState = CrossbowState.UNCHARGED
    }

    override fun requiresUpdateEveryTick(): Boolean = true

    override fun tick() {
        val target = recruit.target ?: return
        val canSee = recruit.sensing.hasLineOfSight(target)
        seeTime = if (canSee) seeTime + 1 else 0

        val distanceToTargetSqr = recruit.distanceToSqr(target)
        if (distanceToTargetSqr > attackRadiusSqr || seeTime < 5) {
            if (--updatePathDelay <= 0) {
                updatePathDelay = 10
                recruit.navigation.moveTo(target, speedModifier)
            }
        } else {
            recruit.navigation.stop()
        }

        recruit.lookControl.setLookAt(target, 30.0f, 30.0f)

        val hand = ProjectileUtil.getWeaponHoldingHand(recruit, Items.CROSSBOW)
        val crossbow = recruit.getItemInHand(hand)
        if (crossbow.isEmpty) {
            recruit.stopUsingItem()
            recruit.setChargingCrossbow(false)
            crossbowState = CrossbowState.UNCHARGED
            return
        }

        when {
            recruit.isUsingItem -> {
                if (recruit.ticksUsingItem >= CrossbowItem.getChargeDuration(crossbow, recruit)) {
                    recruit.releaseUsingItem()
                    recruit.setChargingCrossbow(false)
                    crossbowState = CrossbowState.CHARGED
                    attackDelay = 10
                }
            }

            crossbowState == CrossbowState.CHARGED -> {
                if (--attackDelay <= 0 && canSee) {
                    recruit.performCrossbowAttack(target, 1.6f)
                    crossbowState = CrossbowState.UNCHARGED
                }
            }

            canSee -> {
                if (CrossbowItem.isCharged(crossbow)) {
                    recruit.performCrossbowAttack(target, 1.6f)
                } else {
                    recruit.startUsingItem(hand)
                    recruit.setChargingCrossbow(true)
                    crossbowState = CrossbowState.CHARGING
                }
            }
        }
    }

    private fun isValidTarget(): Boolean {
        val target = recruit.target ?: return false
        return target.isAlive && recruit.distanceToSqr(target) > 9.0 && RecruitBehaviorRules.shouldUseRangedAttack(
            recruit.rangedMode,
            recruit.isHolding(Items.CROSSBOW)
        )
    }
}
