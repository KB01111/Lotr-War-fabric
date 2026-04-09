package com.recruitsfabric.network

import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.FollowState
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer

object ModPayloads {

    fun registerServer() {
        PayloadTypeRegistry.serverboundPlay().register(RecruitCommandPayload.TYPE, RecruitCommandPayload.CODEC)

        ServerPlayNetworking.registerGlobalReceiver(RecruitCommandPayload.TYPE) { payload, ctx ->
            val player: ServerPlayer = ctx.player()
            ctx.server().execute {
                handleCommand(player, payload)
            }
        }
    }

    private fun handleCommand(player: ServerPlayer, payload: RecruitCommandPayload) {
        val level: ServerLevel = player.level()
        val entity = if (payload.entityId >= 0) level.getEntity(payload.entityId) as? AbstractRecruitEntity else null

        entity?.let { recruit ->
            if (!recruit.isOwnedBy(player)) return
            when (payload.action) {
                CommandAction.SET_AGGRO -> recruit.aggroState = AggroState.fromId(payload.value)
                CommandAction.SET_FOLLOW -> recruit.followState = FollowState.fromId(payload.value)
                CommandAction.SET_HOLD_POS -> {
                    recruit.holdPosX = payload.posX
                    recruit.holdPosY = payload.posY
                    recruit.holdPosZ = payload.posZ
                    recruit.followState = FollowState.HOLD_POSITION
                }
                CommandAction.SET_MOVE_POS -> {
                    recruit.holdPosX = payload.posX
                    recruit.holdPosY = payload.posY
                    recruit.holdPosZ = payload.posZ
                    recruit.followState = FollowState.BACK_TO_POS
                }
                CommandAction.DISBAND -> recruit.discard()
                CommandAction.CLEAR_TARGET -> recruit.target = null
                else -> { /* future phases */ }
            }
        }
    }
}
