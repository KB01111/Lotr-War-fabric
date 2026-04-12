package com.recruitsfabric.entity

import com.recruitsfabric.block.RecruitTableBlock
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import kotlin.math.min

class VillagerNobleEntity(type: EntityType<out VillagerNobleEntity>, level: Level) : PathfinderMob(type, level) {

    override fun registerGoals() {
        goalSelector.addGoal(0, FloatGoal(this))
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 0.6))
        goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(7, RandomLookAroundGoal(this))
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: EntitySpawnReason,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)

    public override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS
        if (level().isClientSide) return InteractionResult.SUCCESS

        val serverPlayer = player as? ServerPlayer ?: return InteractionResult.PASS
        return if (hireRecruit(serverPlayer) != null) InteractionResult.SUCCESS else InteractionResult.CONSUME
    }

    fun hireRecruit(serverPlayer: ServerPlayer): AbstractRecruitEntity? {
        val serverLevel = level() as? ServerLevel ?: return null
        val sale = RecruitTableBlock.findNearest(serverLevel, blockPosition(), 4)
        if (sale == null) {
            serverPlayer.sendSystemMessage(Component.translatable("message.recruitsfabric.noble.no_table"))
            return null
        }

        val (tablePos, tableType) = sale
        if (!serverPlayer.isCreative) {
            val emeralds = countEmeralds(serverPlayer)
            if (emeralds < tableType.price) {
                serverPlayer.sendSystemMessage(
                    Component.translatable(
                        "message.recruitsfabric.noble.need_emeralds",
                        tableType.price,
                        Component.translatable(tableType.blockTranslationKey)
                    )
                )
                return null
            }
        }

        val recruit = tableType.createRecruit(serverLevel)
        if (recruit == null) {
            serverPlayer.sendSystemMessage(Component.translatable("message.recruitsfabric.noble.spawn_failed"))
            return null
        }

        val spawnX = tablePos.x + 0.5
        val spawnY = tablePos.y + 1.0
        val spawnZ = tablePos.z + 0.5
        recruit.snapTo(spawnX, spawnY, spawnZ, serverPlayer.yRot, 0.0f)
        recruit.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(tablePos), EntitySpawnReason.MOB_SUMMONED, null)
        recruit.prepareForHire(serverPlayer)

        if (!serverPlayer.isCreative) {
            removeEmeralds(serverPlayer, tableType.price)
        }

        serverLevel.addFreshEntity(recruit)
        serverPlayer.sendSystemMessage(
            Component.translatable(
                "message.recruitsfabric.noble.hired",
                recruit.displayName,
                tableType.price
            )
        )
        return recruit
    }

    companion object {
        fun createAttributes(): AttributeSupplier.Builder =
            createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 32.0)

        private fun countEmeralds(player: ServerPlayer): Int {
            var total = 0
            for (slot in 0 until player.inventory.containerSize) {
                val stack = player.inventory.getItem(slot)
                if (stack.`is`(Items.EMERALD)) {
                    total += stack.count
                }
            }
            return total
        }

        private fun removeEmeralds(player: ServerPlayer, amount: Int) {
            var remaining = amount
            for (slot in 0 until player.inventory.containerSize) {
                if (remaining <= 0) break
                val stack = player.inventory.getItem(slot)
                if (!stack.`is`(Items.EMERALD)) continue

                val toRemove = min(remaining, stack.count)
                stack.shrink(toRemove)
                if (stack.isEmpty) {
                    player.inventory.setItem(slot, ItemStack.EMPTY)
                }
                remaining -= toRemove
            }
            player.inventory.setChanged()
            player.containerMenu.broadcastChanges()
        }
    }
}
