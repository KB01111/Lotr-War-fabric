package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.FollowState
import net.minecraft.world.entity.ai.goal.Goal
import java.util.EnumSet

class FollowOwnerGoal(
    private val recruit: AbstractRecruitEntity,
    private val speedModifier: Double = 1.0,
    private val stopDistance: Float = 3.0f,
    private val startDistance: Float = 6.0f
) : Goal() {

    private var timeToRecalcPath = 0

    init {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK))
    }

    override fun canUse(): Boolean {
        if (recruit.followState != FollowState.FOLLOW) return false
        val owner = recruit.getOwnerEntity() ?: return false
        return recruit.distanceToSqr(owner) > (startDistance * startDistance).toDouble()
    }

    override fun canContinueToUse(): Boolean {
        if (recruit.followState != FollowState.FOLLOW) return false
        val owner = recruit.getOwnerEntity() ?: return false
        return recruit.distanceToSqr(owner) > (stopDistance * stopDistance).toDouble()
    }

    override fun start() {
        timeToRecalcPath = 0
    }

    override fun stop() {
        recruit.navigation.stop()
    }

    override fun tick() {
        val owner = recruit.getOwnerEntity() ?: return
        recruit.lookControl.setLookAt(owner, 10.0f, recruit.maxHeadXRot.toFloat())

        if (--timeToRecalcPath <= 0) {
            timeToRecalcPath = 10
            if (!recruit.isLeashed) {
                recruit.navigation.moveTo(owner, speedModifier)
            }
        }
    }
}
