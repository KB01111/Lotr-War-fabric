package com.recruitsfabric.block

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour

class RecruitTableBlock(
    val tableType: RecruitTableType,
    properties: BlockBehaviour.Properties
) : Block(properties) {

    companion object {
        fun defaultProperties(): BlockBehaviour.Properties =
            BlockBehaviour.Properties.of()
                .strength(2.5f)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops()

        fun findNearest(level: Level, origin: BlockPos, radius: Int): Pair<BlockPos, RecruitTableType>? {
            val min = origin.offset(-radius, -1, -radius)
            val max = origin.offset(radius, 1, radius)
            var bestPos: BlockPos? = null
            var bestType: RecruitTableType? = null
            var bestDist = Double.MAX_VALUE
            for (pos in BlockPos.betweenClosed(min, max)) {
                val block = level.getBlockState(pos).block as? RecruitTableBlock ?: continue
                val dist = pos.distSqr(origin)
                if (dist < bestDist) {
                    bestPos = pos.immutable()
                    bestType = block.tableType
                    bestDist = dist
                }
            }
            return if (bestPos != null && bestType != null) bestPos to bestType else null
        }
    }
}