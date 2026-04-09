package com.recruitsfabric.client

import com.recruitsfabric.client.model.ModEntityModelLayers
import com.recruitsfabric.client.render.RecruitRenderer
import com.recruitsfabric.client.render.VillagerNobleRenderer
import com.recruitsfabric.init.ModEntityTypes
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.LayerDefinition

object RecruitsFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        // Register model layers — all recruits use the standard humanoid body
        val provider = ModelLayerRegistry.TexturedLayerDefinitionProvider {
            LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f), 64, 64)
        }
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.RECRUIT, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.RECRUIT_SHIELDMAN, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.BOWMAN, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.CROSSBOWMAN, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.HORSEMAN, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.NOMAD, provider)
        ModelLayerRegistry.registerModelLayer(ModEntityModelLayers.VILLAGER_NOBLE, provider)

        // Register entity renderers
        EntityRendererRegistry.register(ModEntityTypes.RECRUIT, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.RECRUIT_SHIELDMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.BOWMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.CROSSBOWMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.HORSEMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.NOMAD, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.VILLAGER_NOBLE, ::VillagerNobleRenderer)
    }
}
