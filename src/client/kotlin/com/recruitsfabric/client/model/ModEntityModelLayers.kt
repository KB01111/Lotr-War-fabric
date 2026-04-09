package com.recruitsfabric.client.model

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.resources.Identifier

object ModEntityModelLayers {
    val RECRUIT = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "recruit"), "main")
    val RECRUIT_SHIELDMAN = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "recruit_shieldman"), "main")
    val BOWMAN = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "bowman"), "main")
    val CROSSBOWMAN = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "crossbowman"), "main")
    val HORSEMAN = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "horseman"), "main")
    val NOMAD = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "nomad"), "main")
    val VILLAGER_NOBLE = ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD_ID, "villager_noble"), "main")
}
