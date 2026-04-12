package com.recruitsfabric.network

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

/**
 * Server → Client: tell the client to open the command screen for a recruit.
 */
data class OpenCommandScreenPayload(
    val entityId: Int,
    val aggroStateId: Int,
    val followStateId: Int,
    val defensiveMode: Boolean,
    val rangedMode: Boolean
) : CustomPacketPayload {

    override fun type() = TYPE

    companion object {
        val TYPE: CustomPacketPayload.Type<OpenCommandScreenPayload> =
            CustomPacketPayload.Type(Identifier.fromNamespaceAndPath(MOD_ID, "open_command_screen"))

        val CODEC: StreamCodec<RegistryFriendlyByteBuf, OpenCommandScreenPayload> =
            StreamCodec.composite(
                ByteBufCodecs.INT, OpenCommandScreenPayload::entityId,
                ByteBufCodecs.INT, OpenCommandScreenPayload::aggroStateId,
                ByteBufCodecs.INT, OpenCommandScreenPayload::followStateId,
                ByteBufCodecs.BOOL, OpenCommandScreenPayload::defensiveMode,
                ByteBufCodecs.BOOL, OpenCommandScreenPayload::rangedMode,
                ::OpenCommandScreenPayload
            )
    }
}
