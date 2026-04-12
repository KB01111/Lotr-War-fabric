package com.recruitsfabric.network

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.animal.equine.AbstractHorse

object ModPayloads {
    private const val GROUP_COMMAND_RANGE = 32.0

    private val SUPPORTED_ACTIONS = setOf(
        CommandAction.SET_AGGRO,
        CommandAction.SET_FOLLOW,
        CommandAction.SET_SHIELD,
        CommandAction.SET_HOLD_POS,
        CommandAction.SET_MOVE_POS,
        CommandAction.MOUNT,
        CommandAction.DISMOUNT,
        CommandAction.DISBAND,
        CommandAction.CLEAR_TARGET,
        CommandAction.SET_RANGED
    )

    fun registerServer() {
        // C→S: player commands a recruit
        PayloadTypeRegistry.serverboundPlay().register(RecruitCommandPayload.TYPE, RecruitCommandPayload.CODEC)
        ServerPlayNetworking.registerGlobalReceiver(RecruitCommandPayload.TYPE) { payload, ctx ->
            val player: ServerPlayer = ctx.player()
            ctx.server().execute { handleCommand(player, payload) }
        }

        // S→C: server tells client to open command screen
        PayloadTypeRegistry.clientboundPlay().register(OpenCommandScreenPayload.TYPE, OpenCommandScreenPayload.CODEC)
    }

    fun isImplementedAction(action: CommandAction): Boolean = action in SUPPORTED_ACTIONS

    fun handleCommand(player: ServerPlayer, payload: RecruitCommandPayload) {
        if (!isImplementedAction(payload.action)) {
            player.sendSystemMessage(
                Component.translatable("message.recruitsfabric.command.unsupported", payload.action.name)
            )
            return
        }

        val level: ServerLevel = player.level()
        val recruits = if (payload.entityId == -1) {
            level.getEntitiesOfClass(
                AbstractRecruitEntity::class.java,
                player.boundingBox.inflate(GROUP_COMMAND_RANGE)
            ) { it.isOwnedBy(player) && it.distanceToSqr(player) <= GROUP_COMMAND_RANGE * GROUP_COMMAND_RANGE }
        } else {
            listOfNotNull(level.getEntity(payload.entityId) as? AbstractRecruitEntity)
                .filter { it.isOwnedBy(player) }
        }

        if (recruits.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.recruitsfabric.command.no_recruits"))
            return
        }

        recruits.forEach { applyCommand(player, it, payload) }
    }

    private fun applyCommand(player: ServerPlayer, recruit: AbstractRecruitEntity, payload: RecruitCommandPayload) {
        when (payload.action) {
            CommandAction.SET_AGGRO     -> {
                recruit.aggroState = AggroState.fromId(payload.value)
                if (recruit.aggroState == AggroState.PASSIVE) recruit.target = null
            }
            CommandAction.SET_FOLLOW    -> {
                recruit.followState = FollowState.fromId(payload.value)
                if (recruit.followState == FollowState.FOLLOW || recruit.followState == FollowState.WANDER) {
                    recruit.clearHoldPos()
                }
            }
            CommandAction.SET_SHIELD    -> recruit.defensiveMode = payload.value != 0 && recruit.canUseShieldWall()
            CommandAction.SET_HOLD_POS  -> {
                recruit.holdPosX = recruit.blockX
                recruit.holdPosY = recruit.blockY
                recruit.holdPosZ = recruit.blockZ
                recruit.followState = FollowState.HOLD_POSITION
            }
            CommandAction.SET_MOVE_POS  -> {
                recruit.holdPosX = if (payload.posX == Int.MIN_VALUE) player.blockX else payload.posX
                recruit.holdPosY = if (payload.posY == Int.MIN_VALUE) player.blockY else payload.posY
                recruit.holdPosZ = if (payload.posZ == Int.MIN_VALUE) player.blockZ else payload.posZ
                recruit.followState = FollowState.BACK_TO_POS
            }
            CommandAction.MOUNT         -> mountNearestHorse(recruit)
            CommandAction.DISMOUNT      -> if (recruit.supportsMountCommands() && recruit.isPassenger) recruit.stopRiding()
            CommandAction.DISBAND       -> {
                if (recruit.isPassenger) recruit.stopRiding()
                recruit.ownerUUID = null
                recruit.followState = FollowState.WANDER
                recruit.clearHoldPos()
                recruit.target = null
            }
            CommandAction.CLEAR_TARGET  -> recruit.target = null
            CommandAction.SET_RANGED    -> recruit.rangedMode = payload.value != 0 && recruit.supportsRangedCommands()
            else -> { /* reserved for future phases */ }
        }
    }

    private fun mountNearestHorse(recruit: AbstractRecruitEntity) {
        if (!recruit.supportsMountCommands() || recruit.isPassenger) return

        recruit.level().getEntitiesOfClass(AbstractHorse::class.java, recruit.boundingBox.inflate(6.0)) {
            it.isAlive && it.passengers.isEmpty()
        }.minByOrNull { recruit.distanceToSqr(it) }?.let { recruit.startRiding(it) }
    }

    /** Send the open-command-screen packet from server to client. */
    fun sendOpenCommandScreen(player: ServerPlayer, recruit: AbstractRecruitEntity) {
        ServerPlayNetworking.send(player, OpenCommandScreenPayload(
            recruit.id,
            recruit.aggroState.id,
            recruit.followState.id,
            recruit.defensiveMode,
            recruit.rangedMode
        ))
    }
}