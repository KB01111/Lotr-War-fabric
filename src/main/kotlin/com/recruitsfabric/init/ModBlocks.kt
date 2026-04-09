package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.block.RecruitTableBlock
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.Block

object ModBlocks {

    val RECRUIT_TABLE: Block = reg("recruit_table")
    val BOWMAN_TABLE: Block = reg("bowman_table")
    val SHIELDMAN_TABLE: Block = reg("shieldman_table")
    val CROSSBOWMAN_TABLE: Block = reg("crossbowman_table")
    val HORSEMAN_TABLE: Block = reg("horseman_table")
    val NOMAD_TABLE: Block = reg("nomad_table")

    private fun reg(name: String): Block = Registry.register(
        BuiltInRegistries.BLOCK,
        Identifier.fromNamespaceAndPath(MOD_ID, name),
        RecruitTableBlock()
    )

    fun register() { /* blocks registered via field initialisation */ }
}
