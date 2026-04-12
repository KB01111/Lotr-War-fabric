package com.recruitsfabric

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.RecruitBehaviorRules
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.util.UUID

class RecruitBehaviorRulesTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `raid targeting rejects owner but allows other players`() {
        val ownerUuid = UUID.randomUUID()

        assertFalse(RecruitBehaviorRules.canRaidTargetPlayer(ownerUuid, ownerUuid))
        assertTrue(RecruitBehaviorRules.canRaidTargetPlayer(ownerUuid, UUID.randomUUID()))
        assertTrue(RecruitBehaviorRules.canRaidTargetPlayer(null, UUID.randomUUID()))
    }

    @Test
    fun `eat rule allows eating until max hunger`() {
        assertTrue(RecruitBehaviorRules.shouldEat(0))
        assertTrue(RecruitBehaviorRules.shouldEat(AbstractRecruitEntity.MAX_HUNGER - 1))
        assertFalse(RecruitBehaviorRules.shouldEat(AbstractRecruitEntity.MAX_HUNGER))
        assertFalse(RecruitBehaviorRules.shouldEat(AbstractRecruitEntity.MAX_HUNGER + 5))
    }

    @Test
    fun `hold-position arrival threshold matches navigation rule`() {
        assertTrue(RecruitBehaviorRules.hasReachedHoldPosition(2.25))
        assertTrue(RecruitBehaviorRules.hasReachedHoldPosition(1.0))
        assertFalse(RecruitBehaviorRules.hasReachedHoldPosition(2.26))
    }

    @Test
    fun `ranged attacks require both mode and weapon`() {
        assertTrue(RecruitBehaviorRules.shouldUseRangedAttack(true, true))
        assertFalse(RecruitBehaviorRules.shouldUseRangedAttack(true, false))
        assertFalse(RecruitBehaviorRules.shouldUseRangedAttack(false, true))
        assertFalse(RecruitBehaviorRules.shouldUseRangedAttack(false, false))
    }
}
