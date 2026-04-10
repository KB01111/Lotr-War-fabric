package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.block.RecruitTableBlock
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Block

object ModBlocks {

    @JvmField val RECRUIT_TABLE: Block = reg("recruit_table")
    @JvmField val BOWMAN_TABLE: Block = reg("bowman_table")
    @JvmField val SHIELDMAN_TABLE: Block = reg("shieldman_table")
    @JvmField val CROSSBOWMAN_TABLE: Block = reg("crossbowman_table")
    @JvmField val HORSEMAN_TABLE: Block = reg("horseman_table")
    @JvmField val NOMAD_TABLE: Block = reg("nomad_table")

    private fun reg(name: String): Block {
        val id = Identifier.fromNamespaceAndPath(MOD_ID, name)
        val key = ResourceKey.create(Registries.BLOCK, id)
        return Registry.register(
            BuiltInRegistries.BLOCK, id,
            RecruitTableBlock(RecruitTableBlock.defaultProperties().setId(key))
        )
    }

    fun register() { /* blocks registered via field initialisation */ }
}
