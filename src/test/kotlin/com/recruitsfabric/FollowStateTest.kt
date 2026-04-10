package com.recruitsfabric

import com.recruitsfabric.entity.FollowState
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class FollowStateTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `fromId returns correct state for each ordinal`() {
        assertEquals(FollowState.WANDER, FollowState.fromId(0))
        assertEquals(FollowState.FOLLOW, FollowState.fromId(1))
        assertEquals(FollowState.HOLD_POSITION, FollowState.fromId(2))
        assertEquals(FollowState.BACK_TO_POS, FollowState.fromId(3))
    }

    @Test
    fun `fromId clamps out-of-range to FOLLOW`() {
        assertEquals(FollowState.FOLLOW, FollowState.fromId(-1))
        assertEquals(FollowState.FOLLOW, FollowState.fromId(50))
    }

    @Test
    fun `all states have distinct ids`() {
        val ids = FollowState.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "All FollowState ids must be unique")
    }

    @Test
    fun `roundtrip fromId is identity`() {
        for (state in FollowState.entries) {
            assertEquals(state, FollowState.fromId(state.id), "fromId roundtrip failed for $state")
        }
    }
}
