package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.FollowState
import com.recruitsfabric.entity.RecruitBehaviorRules
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class NavigateToPositionGoal(
    private val recruit: AbstractRecruitEntity,
    private val speedModifier: Double = 1.1
) : Goal() {

    init {
        setFlags(EnumSet.of(Flag.MOVE))
    }

    override fun canUse(): Boolean =
        recruit.followState == FollowState.BACK_TO_POS && recruit.hasHoldPos

    override fun canContinueToUse(): Boolean {
        val vec = recruit.holdVec ?: return false
        return recruit.followState == FollowState.BACK_TO_POS &&
            recruit.hasHoldPos &&
            !RecruitBehaviorRules.hasReachedHoldPosition(recruit.distanceToSqr(vec.x, vec.y, vec.z))
    }

    override fun start() {
        val vec = recruit.holdVec ?: return
        recruit.navigation.moveTo(vec.x, vec.y, vec.z, speedModifier)
    }

    override fun stop() {
        recruit.navigation.stop()
    }
    override fun tick() {
        val vec = recruit.holdVec ?: return
        val distanceToGoalSqr = recruit.distanceToSqr(vec.x, vec.y, vec.z)
        if (RecruitBehaviorRules.hasReachedHoldPosition(distanceToGoalSqr)) {
            recruit.navigation.stop()
            // Switch to hold — canContinueToUse() returns false next tick, goal drops cleanly
            recruit.followState = FollowState.HOLD_POSITION
        } else if (!recruit.navigation.isInProgress) {
            recruit.navigation.moveTo(vec.x, vec.y, vec.z, speedModifier)
        }
    }
}
