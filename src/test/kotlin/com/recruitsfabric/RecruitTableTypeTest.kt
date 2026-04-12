package com.recruitsfabric

import com.recruitsfabric.block.RecruitTableType
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class RecruitTableTypeTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun setup() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
        }
    }

    @Test
    fun `all recruit tables have a positive emerald cost`() {
        RecruitTableType.entries.forEach { type ->
            assertTrue(type.price > 0, "${type.name} should cost emeralds")
        }
    }

    @Test
    fun `table translation keys match registered block paths`() {
        RecruitTableType.entries.forEach { type ->
            assertEquals("block.recruitsfabric.${type.blockPath}", type.blockTranslationKey)
        }
    }
}
