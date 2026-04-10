package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.inventory.RecruitInventoryMenu
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.Identifier

object ModMenuTypes {

    /**
     * Menu type for the recruit inventory screen.
     * The extra data (D) passed from server→client is the recruit entity's ID (Int).
     */
    val RECRUIT_INVENTORY: ExtendedMenuType<RecruitInventoryMenu, Int> = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(MOD_ID, "recruit_inventory"),
        ExtendedMenuType(
            { syncId, inv, entityId -> RecruitInventoryMenu(syncId, inv, entityId) },
            ByteBufCodecs.INT
        )
    )

    fun register() { /* registration happens at field init time */ }
}
