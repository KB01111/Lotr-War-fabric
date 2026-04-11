package com.recruitsfabric.entity

import java.util.UUID

object RecruitBehaviorRules {
    const val HOLD_POSITION_ARRIVAL_DISTANCE_SQR = 2.25

    fun canRaidTargetPlayer(ownerUuid: UUID?, candidateUuid: UUID): Boolean =
        ownerUuid == null || ownerUuid != candidateUuid

    fun shouldEat(currentHunger: Int): Boolean =
        currentHunger < AbstractRecruitEntity.MAX_HUNGER

    fun hasReachedHoldPosition(distanceToGoalSqr: Double): Boolean =
        distanceToGoalSqr <= HOLD_POSITION_ARRIVAL_DISTANCE_SQR

    fun shouldUseRangedAttack(rangedMode: Boolean, hasRequiredWeapon: Boolean): Boolean =
        rangedMode && hasRequiredWeapon
}
