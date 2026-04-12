package com.recruitsfabric.client

import com.recruitsfabric.network.CommandAction
import com.recruitsfabric.network.RecruitCommandPayload
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking

/** Client-side helpers for sending packets to the server. */
object ClientNetworking {

    fun sendCommand(
        entityId: Int,
        action: CommandAction,
        value: Int,
        posX: Int = Int.MIN_VALUE,
        posY: Int = Int.MIN_VALUE,
        posZ: Int = Int.MIN_VALUE
    ) {
        ClientPlayNetworking.send(RecruitCommandPayload(action, entityId, value, posX, posY, posZ))
    }
}