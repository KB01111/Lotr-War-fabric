package com.recruitsfabric.client

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraft.resources.Identifier

object KeyBindings {
    /** Custom key category for Recruits Fabric controls. */
    val CATEGORY: KeyMapping.Category = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath("recruitsfabric", "key_category")
    )

    val OPEN_COMMAND_SCREEN = KeyMapping(
        "key.recruitsfabric.command_screen",
        InputConstants.Type.KEYSYM,
        InputConstants.KEY_R,
        CATEGORY
    )
}
