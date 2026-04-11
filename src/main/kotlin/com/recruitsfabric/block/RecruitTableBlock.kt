package com.recruitsfabric.block

import com.recruitsfabric.entity.VillagerNobleEntity
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult

class RecruitTableBlock(properties: BlockBehaviour.Properties) : Block(properties) {

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hit: BlockHitResult
    ): InteractionResult {
        if (level.isClientSide) return InteractionResult.SUCCESS

        val cx = pos.x + 0.5
        val cy = pos.y + 0.5
        val cz = pos.z + 0.5
        val searchBox = AABB(cx - 16, cy - 16, cz - 16, cx + 16, cy + 16, cz + 16)
        val nobles = level.getEntitiesOfClass(VillagerNobleEntity::class.java, searchBox)
            .filter { it.distanceToSqr(cx, cy, cz) <= 16.0 * 16.0 }

        if (nobles.isEmpty()) {
            player.sendSystemMessage(Component.literal("No Noble Villager nearby."))
            return InteractionResult.FAIL
        }

        val nearest = nobles.minByOrNull { it.distanceToSqr(cx, cy, cz) }!!
        nearest.tryHire(player)
        return InteractionResult.SUCCESS
    }

    companion object {
        fun defaultProperties(): BlockBehaviour.Properties =
            BlockBehaviour.Properties.of()
                .strength(2.5f)
                .sound(SoundType.WOOD)
                .requiresCorrectToolForDrops()
    }
}
