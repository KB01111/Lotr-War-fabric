package com.recruitsfabric.client.render

import net.minecraft.resources.Identifier

object RenderTextures {
    val FALLBACK_VILLAGER_TEXTURE: Identifier =
        Identifier.withDefaultNamespace("textures/entity/villager/villager.png")

    fun recruitTexture(variant: Int): Identifier =
        when (variant) {
            else -> FALLBACK_VILLAGER_TEXTURE
        }

    fun villagerNobleTexture(variant: Int): Identifier =
        when (variant) {
            else -> FALLBACK_VILLAGER_TEXTURE
        }
}
}
