package com.recruitsfabric.network

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
import net.minecraft.world.entity.animal.equine.AbstractHorse
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer

object ModPayloads {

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

    private fun handleCommand(player: ServerPlayer, payload: RecruitCommandPayload) {
        val level: ServerLevel = player.level()
        val entity = if (payload.entityId >= 0) level.getEntity(payload.entityId) as? AbstractRecruitEntity else null

        if (payload.entityId == -1) {
            // Group command: apply to all owned recruits in range
            level.getEntitiesOfClass(AbstractRecruitEntity::class.java, player.boundingBox.inflate(200.0)) {
                it.isOwnedBy(player) && (it.listen || (payload.action == CommandAction.LISTEN && payload.value != 0))
            }.forEach { applyCommand(it, payload) }
        } else {
            entity?.let { if (it.isOwnedBy(player)) applyCommand(it, payload) }
        }
    }

    private fun applyCommand(recruit: AbstractRecruitEntity, payload: RecruitCommandPayload) {
        when (payload.action) {
            CommandAction.SET_AGGRO     -> recruit.aggroState = AggroState.fromId(payload.value)
            CommandAction.SET_FOLLOW    -> recruit.followState = FollowState.fromId(payload.value)
            CommandAction.SET_HOLD_POS  -> {
                recruit.holdPosX = payload.posX; recruit.holdPosY = payload.posY; recruit.holdPosZ = payload.posZ
                recruit.followState = FollowState.HOLD_POSITION
            }
            CommandAction.SET_MOVE_POS  -> {
                recruit.holdPosX = payload.posX; recruit.holdPosY = payload.posY; recruit.holdPosZ = payload.posZ
                recruit.followState = FollowState.BACK_TO_POS
            }
            CommandAction.DISBAND       -> recruit.discard()
            CommandAction.CLEAR_TARGET  -> recruit.target = null
            CommandAction.SET_SHIELD    -> recruit.shieldMode = payload.value != 0
            CommandAction.LISTEN        -> recruit.listen = payload.value != 0
            CommandAction.SET_GROUP     -> recruit.groupId = payload.value
            CommandAction.SET_RANGED    -> if (recruit.supportsRangedCommands()) {
                recruit.rangedMode = payload.value != 0
            }
            CommandAction.MOUNT         -> mountNearestHorse(recruit)
            CommandAction.DISMOUNT      -> if (recruit.supportsMountCommands()) {
                recruit.stopRiding()
            }
        }
    }

    private fun mountNearestHorse(recruit: AbstractRecruitEntity) {
        if (!recruit.supportsMountCommands() || recruit.isPassenger) return

        val nearestHorse = recruit.level().getEntitiesOfClass(
            AbstractHorse::class.java,
            recruit.boundingBox.inflate(8.0)
        ) { horse ->
            horse.isAlive && !horse.isVehicle
        }.minByOrNull(recruit::distanceToSqr)

        nearestHorse?.let { horse -> recruit.startRiding(horse, true, true) }
    }

    /** Send the open-command-screen packet from server to client. */
    fun sendOpenCommandScreen(player: ServerPlayer, recruit: AbstractRecruitEntity) {
        ServerPlayNetworking.send(player, OpenCommandScreenPayload(
            recruit.id, recruit.aggroState.id, recruit.followState.id
        ))
    }
}
