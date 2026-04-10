package com.recruitsfabric.command

import com.mojang.brigadier.CommandDispatcher
import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.AABB

object RecruitsCommand {

    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        dispatcher.register(
            Commands.literal("recruits")
                // no permission requirement — all players can command their own recruits
                .then(Commands.literal("follow").executes { ctx ->
                    applyToOwned(ctx.source.playerOrException, Component.literal("All recruits are now following you.")) {
                        it.followState = FollowState.FOLLOW
                    }
                })
                .then(Commands.literal("hold").executes { ctx ->
                    val p = ctx.source.playerOrException
                    applyToOwned(p, Component.literal("All recruits are holding position.")) { recruit ->
                        recruit.holdPosX = recruit.blockX
                        recruit.holdPosY = recruit.blockY
                        recruit.holdPosZ = recruit.blockZ
                        recruit.followState = FollowState.HOLD_POSITION
                    }
                })
                .then(Commands.literal("wander").executes { ctx ->
                    applyToOwned(ctx.source.playerOrException, Component.literal("All recruits are wandering.")) {
                        it.followState = FollowState.WANDER
                    }
                })
                .then(Commands.literal("disband").executes { ctx ->
                    applyToOwned(ctx.source.playerOrException, Component.literal("All recruits disbanded.")) {
                        it.ownerUUID = null
                        it.followState = FollowState.WANDER
                    }
                })
                .then(
                    Commands.literal("aggro")
                        .then(Commands.literal("passive").executes { ctx ->
                            applyToOwned(ctx.source.playerOrException, Component.literal("Recruits set to Passive.")) {
                                it.aggroState = AggroState.PASSIVE
                            }
                        })
                        .then(Commands.literal("neutral").executes { ctx ->
                            applyToOwned(ctx.source.playerOrException, Component.literal("Recruits set to Neutral.")) {
                                it.aggroState = AggroState.NEUTRAL
                            }
                        })
                        .then(Commands.literal("aggressive").executes { ctx ->
                            applyToOwned(ctx.source.playerOrException, Component.literal("Recruits set to Aggressive.")) {
                                it.aggroState = AggroState.AGGRESSIVE
                            }
                        })
                        .then(Commands.literal("raid").executes { ctx ->
                            applyToOwned(ctx.source.playerOrException, Component.literal("Recruits set to Raid mode!")) {
                                it.aggroState = AggroState.RAID
                            }
                        })
                )
                .then(Commands.literal("count").executes { ctx ->
                    val player = ctx.source.playerOrException
                    val count = getOwned(player).size
                    player.sendSystemMessage(Component.literal("You have $count recruits nearby."))
                    1
                })
        )
    }

    private fun applyToOwned(player: ServerPlayer, feedback: Component, action: (AbstractRecruitEntity) -> Unit): Int {
        val recruits = getOwned(player)
        recruits.forEach(action)
        player.sendSystemMessage(feedback)
        return recruits.size
    }

    private fun getOwned(player: ServerPlayer): List<AbstractRecruitEntity> =
        player.level().getEntitiesOfClass(
            AbstractRecruitEntity::class.java,
            AABB(player.x - 200, player.y - 50, player.z - 200, player.x + 200, player.y + 50, player.z + 200)
        ) { it.isOwnedBy(player) }
}
