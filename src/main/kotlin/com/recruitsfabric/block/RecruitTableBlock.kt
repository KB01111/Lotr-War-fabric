package com.recruitsfabric.block

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour

class RecruitTableBlock : Block(
    BlockBehaviour.Properties.of()
        .strength(2.5f)
        .sound(SoundType.WOOD)
        .requiresCorrectToolForDrops()
)
