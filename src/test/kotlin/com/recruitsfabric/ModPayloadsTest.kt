package com.recruitsfabric

import com.recruitsfabric.network.CommandAction
import com.recruitsfabric.network.ModPayloads
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class ModPayloadsTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `playable core command actions are explicitly implemented`() {
        val expected = setOf(
            CommandAction.SET_AGGRO,
            CommandAction.SET_FOLLOW,
            CommandAction.SET_SHIELD,
            CommandAction.SET_HOLD_POS,
            CommandAction.SET_MOVE_POS,
            CommandAction.MOUNT,
            CommandAction.DISMOUNT,
            CommandAction.DISBAND,
            CommandAction.CLEAR_TARGET,
            CommandAction.SET_RANGED
        )

        val actual = CommandAction.values().filter { ModPayloads.isImplementedAction(it) }.toSet()

        assertTrue(actual == expected, "Expected implemented actions to match exactly. Expected: $expected, Actual: $actual")
    }

    @Test
    fun `reserved command actions stay unsupported for later phases`() {
        assertFalse(ModPayloads.isImplementedAction(CommandAction.LISTEN))
        assertFalse(ModPayloads.isImplementedAction(CommandAction.SET_GROUP))
    }
}