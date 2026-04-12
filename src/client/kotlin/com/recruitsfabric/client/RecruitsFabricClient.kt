package com.recruitsfabric.client

import com.recruitsfabric.client.model.ModEntityModelLayers
import com.recruitsfabric.client.screen.CommandScreen
import com.recruitsfabric.client.screen.RecruitInventoryScreen
import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
import com.recruitsfabric.init.ModEntityTypes
import com.recruitsfabric.init.ModMenuTypes
import com.recruitsfabric.network.OpenCommandScreenPayload
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.LayerDefinition
import com.recruitsfabric.client.render.RecruitRenderer
import com.recruitsfabric.client.render.VillagerNobleRenderer

object RecruitsFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        // ── Model layers ──────────────────────────────────────────────────────
        val humanoidLayer = ModelLayerRegistry.TexturedLayerDefinitionProvider {
            LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0f), 64, 64)
        }
        ModEntityModelLayers.run {
            ModelLayerRegistry.registerModelLayer(RECRUIT, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(RECRUIT_SHIELDMAN, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(BOWMAN, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(CROSSBOWMAN, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(HORSEMAN, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(NOMAD, humanoidLayer)
            ModelLayerRegistry.registerModelLayer(VILLAGER_NOBLE, humanoidLayer)
        }

        // ── Entity renderers ──────────────────────────────────────────────────
        EntityRendererRegistry.register(ModEntityTypes.RECRUIT, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.RECRUIT_SHIELDMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.BOWMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.CROSSBOWMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.HORSEMAN, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.NOMAD, ::RecruitRenderer)
        EntityRendererRegistry.register(ModEntityTypes.VILLAGER_NOBLE, ::VillagerNobleRenderer)

        // ── Inventory screen ──────────────────────────────────────────────────
        MenuScreens.register(ModMenuTypes.RECRUIT_INVENTORY, ::RecruitInventoryScreen)

        // ── Key binding (R → open command screen for nearby owned recruits) ──
        val cmdKey = KeyMappingHelper.registerKeyMapping(KeyBindings.OPEN_COMMAND_SCREEN)
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            while (cmdKey.consumeClick()) {
                openCommandScreenForNearestRecruit(client)
            }
        }

        // ── S→C: open command screen ──────────────────────────────────────────
        ClientPlayNetworking.registerGlobalReceiver(OpenCommandScreenPayload.TYPE) { payload, ctx ->
            ctx.client().execute {
                Minecraft.getInstance().setScreen(
                    CommandScreen(
                        payload.entityId,
                        AggroState.fromId(payload.aggroStateId),
                        FollowState.fromId(payload.followStateId),
                        payload.defensiveMode,
                        payload.rangedMode
                    )
                )
            }
        }
    }

    private fun openCommandScreenForNearestRecruit(client: Minecraft) {
        val player = client.player ?: return
        val level = client.level ?: return
        val recruit = level.entitiesForRendering()
            .filterIsInstance<com.recruitsfabric.entity.AbstractRecruitEntity>()
            .filter { it.isOwnedBy(player) }
            .minByOrNull { it.distanceToSqr(player) } ?: return

        client.setScreen(
            CommandScreen(-1, recruit.aggroState, recruit.followState, recruit.defensiveMode, recruit.rangedMode)
        )
    }
}
