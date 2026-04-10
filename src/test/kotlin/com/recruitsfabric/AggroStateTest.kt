package com.recruitsfabric

import com.recruitsfabric.entity.AggroState
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class AggroStateTest {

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
        assertEquals(AggroState.PASSIVE, AggroState.fromId(0))
        assertEquals(AggroState.NEUTRAL, AggroState.fromId(1))
        assertEquals(AggroState.AGGRESSIVE, AggroState.fromId(2))
        assertEquals(AggroState.RAID, AggroState.fromId(3))
    }

    @Test
    fun `fromId clamps out-of-range to NEUTRAL`() {
        assertEquals(AggroState.NEUTRAL, AggroState.fromId(-1))
        assertEquals(AggroState.NEUTRAL, AggroState.fromId(99))
    }

    @Test
    fun `ids are sequential and unique`() {
        val ids = AggroState.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "All AggroState ids must be unique")
        assertEquals(listOf(0, 1, 2, 3), ids.sorted())
    }

    @Test
    fun `roundtrip fromId is identity`() {
        for (state in AggroState.entries) {
            assertEquals(state, AggroState.fromId(state.id), "fromId roundtrip failed for $state")
        }
    }
}
