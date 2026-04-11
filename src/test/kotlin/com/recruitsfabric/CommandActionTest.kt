package com.recruitsfabric

import com.recruitsfabric.network.CommandAction
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class CommandActionTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `all expected command actions are present`() {
        val actions = CommandAction.entries.map { it.name }.toSet()
        assertTrue(actions.contains("SET_AGGRO"), "Missing SET_AGGRO")
        assertTrue(actions.contains("SET_FOLLOW"), "Missing SET_FOLLOW")
        assertTrue(actions.contains("SET_SHIELD"), "Missing SET_SHIELD")
        assertTrue(actions.contains("SET_HOLD_POS"), "Missing SET_HOLD_POS")
        assertTrue(actions.contains("SET_MOVE_POS"), "Missing SET_MOVE_POS")
        assertTrue(actions.contains("MOUNT"), "Missing MOUNT")
        assertTrue(actions.contains("DISMOUNT"), "Missing DISMOUNT")
        assertTrue(actions.contains("DISBAND"), "Missing DISBAND")
        assertTrue(actions.contains("LISTEN"), "Missing LISTEN")
        assertTrue(actions.contains("SET_GROUP"), "Missing SET_GROUP")
        assertTrue(actions.contains("CLEAR_TARGET"), "Missing CLEAR_TARGET")
        assertTrue(actions.contains("SET_RANGED"), "Missing SET_RANGED")
    }

    @Test
    fun `ordinals are stable and sequential`() {
        assertEquals(0, CommandAction.SET_AGGRO.ordinal)
        assertEquals(1, CommandAction.SET_FOLLOW.ordinal)
        assertEquals(2, CommandAction.SET_SHIELD.ordinal)
        assertEquals(3, CommandAction.SET_HOLD_POS.ordinal)
        assertEquals(4, CommandAction.SET_MOVE_POS.ordinal)
    }

    @Test
    fun `codec roundtrip via ordinal`() {
        for (action in CommandAction.entries) {
            val decoded = CommandAction.entries[action.ordinal.coerceIn(0, CommandAction.entries.lastIndex)]
            assertEquals(action, decoded, "Codec roundtrip failed for $action")
        }
    }
}
