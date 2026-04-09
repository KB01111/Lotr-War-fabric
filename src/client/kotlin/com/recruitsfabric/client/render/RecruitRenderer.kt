package com.recruitsfabric.client.render

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.client.model.ModEntityModelLayers
import com.recruitsfabric.entity.AbstractRecruitEntity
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
    }

    override fun getTextureLocation(state: RecruitRenderState): Identifier =
        Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/recruit/default.png")
}
