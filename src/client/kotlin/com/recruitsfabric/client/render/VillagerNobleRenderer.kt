package com.recruitsfabric.client.render

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.client.model.ModEntityModelLayers
import com.recruitsfabric.entity.VillagerNobleEntity
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.HumanoidMobRenderer
import net.minecraft.resources.Identifier

class VillagerNobleRenderer(context: EntityRendererProvider.Context) :
    HumanoidMobRenderer<VillagerNobleEntity, VillagerNobleRenderState, HumanoidModel<VillagerNobleRenderState>>(
        context,
        HumanoidModel(context.bakeLayer(ModEntityModelLayers.VILLAGER_NOBLE)),
        0.5f
    ) {

    override fun createRenderState(): VillagerNobleRenderState = VillagerNobleRenderState()

    override fun getTextureLocation(state: VillagerNobleRenderState): Identifier =
        Identifier.fromNamespaceAndPath(MOD_ID, "textures/entity/recruit/noble.png")
}
