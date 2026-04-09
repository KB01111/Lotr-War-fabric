package com.recruitsfabric.network

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class RecruitCommandPayload(
    val action: CommandAction,
    val entityId: Int,
    val value: Int,
    val posX: Int,
    val posY: Int,
    val posZ: Int
) : CustomPacketPayload {

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE

    companion object {
        val TYPE: CustomPacketPayload.Type<RecruitCommandPayload> =
            CustomPacketPayload.Type(Identifier.fromNamespaceAndPath(MOD_ID, "recruit_command"))

        // Use explicit StreamCodec.of to avoid ByteBuf vs RegistryFriendlyByteBuf type mismatch
        private val ACTION_CODEC: StreamCodec<RegistryFriendlyByteBuf, CommandAction> =
            StreamCodec.of(
                { buf: RegistryFriendlyByteBuf, action: CommandAction -> buf.writeVarInt(action.ordinal) },
                { buf: RegistryFriendlyByteBuf -> CommandAction.entries[buf.readVarInt().coerceIn(0, CommandAction.entries.lastIndex)] }
            )

        val CODEC: StreamCodec<RegistryFriendlyByteBuf, RecruitCommandPayload> =
            StreamCodec.composite(
                ACTION_CODEC, RecruitCommandPayload::action,
                ByteBufCodecs.INT, RecruitCommandPayload::entityId,
                ByteBufCodecs.INT, RecruitCommandPayload::value,
                ByteBufCodecs.INT, RecruitCommandPayload::posX,
                ByteBufCodecs.INT, RecruitCommandPayload::posY,
                ByteBufCodecs.INT, RecruitCommandPayload::posZ,
                ::RecruitCommandPayload
            )
    }
}
