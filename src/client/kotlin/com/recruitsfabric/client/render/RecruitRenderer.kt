package com.recruitsfabric.client.render

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.client.model.ModEntityModelLayers
import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.init.ModEntityTypes
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.resources.Identifier

class RecruitRenderer(context: EntityRendererProvider.Context) :
    HumanoidMobRenderer<AbstractRecruitEntity, RecruitRenderState, HumanoidModel<RecruitRenderState>>(
        context,
        HumanoidModel(context.bakeLayer(ModEntityModelLayers.RECRUIT)),
        0.5f
    ) {

    override fun createRenderState(): RecruitRenderState = RecruitRenderState()

    override fun extractRenderState(
        entity: AbstractRecruitEntity,
        state: RecruitRenderState,
        partialTick: Float
    ) {
        super.extractRenderState(entity, state, partialTick)
        state.variant = entity.variant
        state.aggroStateId = entity.aggroState.id
        state.texturePath = when (entity.type) {
            ModEntityTypes.RECRUIT -> "textures/entity/recruit/recruit.png"
            ModEntityTypes.RECRUIT_SHIELDMAN -> "textures/entity/recruit/shieldman.png"
            ModEntityTypes.BOWMAN -> "textures/entity/recruit/bowman.png"
            ModEntityTypes.CROSSBOWMAN -> "textures/entity/recruit/crossbowman.png"
            ModEntityTypes.HORSEMAN -> "textures/entity/recruit/horseman.png"
            ModEntityTypes.NOMAD -> "textures/entity/recruit/nomad.png"
            else -> "textures/entity/recruit/recruit.png"
        }
        state.textureIdentifier = Identifier.fromNamespaceAndPath(MOD_ID, state.texturePath)
    }

    override fun getTextureLocation(state: RecruitRenderState): Identifier =
        state.textureIdentifier
}