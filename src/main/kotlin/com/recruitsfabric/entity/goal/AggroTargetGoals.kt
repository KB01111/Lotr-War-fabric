package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.RecruitBehaviorRules
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player

/**
 * Targets monsters when the recruit is in AGGRESSIVE or RAID mode.
 */
class AggroTargetMonsterGoal(private val recruit: AbstractRecruitEntity) :
    NearestAttackableTargetGoal<Monster>(recruit, Monster::class.java, true, false) {

    override fun canUse(): Boolean {
        val state = recruit.aggroState
        if (state != AggroState.AGGRESSIVE && state != AggroState.RAID) return false
        return super.canUse()
    }

    override fun canContinueToUse(): Boolean {
        val state = recruit.aggroState
        if (state != AggroState.AGGRESSIVE && state != AggroState.RAID) return false
        return super.canContinueToUse()
    }
}

/**
 * Targets players when the recruit is in RAID mode.
 */
class AggroTargetPlayerGoal(private val recruit: AbstractRecruitEntity) :
    NearestAttackableTargetGoal<Player>(
        recruit,
        Player::class.java,
        10,
        true,
        false,
        TargetingConditions.Selector { candidate, _ ->
            candidate is Player && RecruitBehaviorRules.canRaidTargetPlayer(recruit.ownerUUID, candidate.uuid)
        }
    ) {

    override fun canUse(): Boolean {
        if (recruit.aggroState != AggroState.RAID) return false
        if (!super.canUse()) return false
        val owner = recruit.getOwnerEntity() ?: return true
        return target?.uuid != owner.uuid
    }

    override fun canContinueToUse(): Boolean {
        if (recruit.aggroState != AggroState.RAID) return false
        val owner = recruit.getOwnerEntity()
        if (owner != null && target?.uuid == owner.uuid) return false
        return super.canContinueToUse()
    }
}
