package com.recruitsfabric.network

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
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
                it.isOwnedBy(player)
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
            else -> { /* deferred: MOUNT, DISMOUNT, LISTEN, SET_GROUP, SET_RANGED */ }
        }
    }

    /** Send the open-command-screen packet from server to client. */
    fun sendOpenCommandScreen(player: ServerPlayer, recruit: AbstractRecruitEntity) {
        ServerPlayNetworking.send(player, OpenCommandScreenPayload(
            recruit.id, recruit.aggroState.id, recruit.followState.id
        ))
    }
}
