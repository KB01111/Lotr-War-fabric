package com.recruitsfabric.entity

import com.recruitsfabric.init.ModEntityTypes
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level

class VillagerNobleEntity(type: EntityType<out VillagerNobleEntity>, level: Level) : AbstractRecruitEntity(type, level) {

    override fun registerGoals() {
        // Nobles don't fight — override completely (no super call)
        goalSelector.addGoal(0, FloatGoal(this))
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 0.6))
        goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(7, RandomLookAroundGoal(this))
    }

    /** Called by the block when a player right-clicks a recruit table nearby. */
    fun tryHire(player: Player): InteractionResult = mobInteract(player, InteractionHand.MAIN_HAND)

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS
        if (level().isClientSide) return InteractionResult.SUCCESS

        player as? ServerPlayer ?: return InteractionResult.PASS

        // Count emeralds in the player's full inventory
        val emeraldCount = (0 until player.inventory.containerSize).sumOf { slot ->
            val stack = player.inventory.getItem(slot)
            if (stack.item === Items.EMERALD) stack.count else 0
        }

        if (emeraldCount < HIRE_COST) {
            player.sendSystemMessage(
                Component.literal("You need $HIRE_COST emeralds to hire a Recruit. (You have $emeraldCount)")
            )
            return InteractionResult.FAIL
        }

        // Spawn a Recruit near the noble
        val serverLevel = level() as ServerLevel
        val recruit = ModEntityTypes.RECRUIT.create(serverLevel, EntitySpawnReason.MOB_SUMMONED)
            ?: return InteractionResult.FAIL

        val offsetX = (random.nextDouble() - 0.5) * 2.0
        val offsetZ = (random.nextDouble() - 0.5) * 2.0
        recruit.setPos(x + offsetX, y, z + offsetZ)
        recruit.finalizeSpawn(
            serverLevel,
            serverLevel.getCurrentDifficultyAt(recruit.blockPosition()),
            EntitySpawnReason.MOB_SUMMONED,
            null
        )
        recruit.followState = FollowState.FOLLOW
        if (!serverLevel.addFreshEntity(recruit)) return InteractionResult.FAIL

        // Deduct emeralds only after the recruit was created and added successfully.
        var remaining = HIRE_COST
        for (slot in 0 until player.inventory.containerSize) {
            if (remaining <= 0) break
            val stack = player.inventory.getItem(slot)
            if (stack.item === Items.EMERALD) {
                val toRemove = minOf(remaining, stack.count)
                stack.shrink(toRemove)
                remaining -= toRemove
            }
        }

        player.sendSystemMessage(Component.literal("You have hired a Recruit!"))
        return InteractionResult.SUCCESS
    }

    companion object {
        const val HIRE_COST = 5

        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 32.0)
    }
}
