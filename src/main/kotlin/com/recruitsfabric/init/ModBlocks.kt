package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.block.RecruitTableBlock
import com.recruitsfabric.block.RecruitTableType
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Block

object ModBlocks {

    @JvmField val RECRUIT_TABLE: Block = reg(RecruitTableType.RECRUIT)
    @JvmField val BOWMAN_TABLE: Block = reg(RecruitTableType.BOWMAN)
    @JvmField val SHIELDMAN_TABLE: Block = reg(RecruitTableType.SHIELDMAN)
    @JvmField val CROSSBOWMAN_TABLE: Block = reg(RecruitTableType.CROSSBOWMAN)
    @JvmField val HORSEMAN_TABLE: Block = reg(RecruitTableType.HORSEMAN)
    @JvmField val NOMAD_TABLE: Block = reg(RecruitTableType.NOMAD)

    private fun reg(type: RecruitTableType): Block {
        val name = type.blockPath
        val id = Identifier.fromNamespaceAndPath(MOD_ID, name)
        val key = ResourceKey.create(Registries.BLOCK, id)
        return Registry.register(
            BuiltInRegistries.BLOCK, id,
            RecruitTableBlock(type, RecruitTableBlock.defaultProperties().setId(key))
        )
    }

    fun register() { /* blocks registered via field initialisation */ }
}
