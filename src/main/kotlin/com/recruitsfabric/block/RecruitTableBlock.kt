package com.recruitsfabric.block

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour

class RecruitTableBlock(properties: BlockBehaviour.Properties) : Block(properties) {

    companion object {
        fun defaultProperties(): BlockBehaviour.Properties =
            BlockBehaviour.Properties.of()
                .strength(2.5f)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops()
    }
}
