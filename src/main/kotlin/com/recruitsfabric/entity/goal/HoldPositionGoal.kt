package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.FollowState
import com.recruitsfabric.entity.RecruitBehaviorRules
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class HoldPositionGoal(
    private val recruit: AbstractRecruitEntity
) : Goal() {

    init {
        setFlags(EnumSet.of(Flag.MOVE))
    }

    override fun canUse(): Boolean =
        recruit.followState == FollowState.HOLD_POSITION && recruit.hasHoldPos

    override fun canContinueToUse(): Boolean =
        recruit.followState == FollowState.HOLD_POSITION && recruit.hasHoldPos

    override fun start() {
        val vec = recruit.holdVec ?: return
        val distSq = recruit.distanceToSqr(vec.x, vec.y, vec.z)
        if (!RecruitBehaviorRules.hasReachedHoldPosition(distSq)) {
            recruit.navigation.moveTo(vec.x, vec.y, vec.z, 1.0)
        }
    }

    override fun stop() {
        recruit.navigation.stop()
    }
    override fun tick() {
        val vec = recruit.holdVec ?: return
        val distSq = recruit.distanceToSqr(vec.x, vec.y, vec.z)
        if (RecruitBehaviorRules.hasReachedHoldPosition(distSq)) {
            recruit.navigation.stop()
        } else if (!recruit.navigation.isInProgress) {
            recruit.navigation.moveTo(vec.x, vec.y, vec.z, 1.0)
        }
    }
}
