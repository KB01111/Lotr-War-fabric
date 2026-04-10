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
        posX: Int = 0,
        posY: Int = 0,
        posZ: Int = 0
    ) {
        ClientPlayNetworking.send(RecruitCommandPayload(action, entityId, value, posX, posY, posZ))
    }
}
