package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SpawnEggItem
import net.minecraft.world.item.component.TypedEntityData
import net.minecraft.world.level.block.Block

object ModItems {

    // Block items
    @JvmField val RECRUIT_TABLE = blockItem("recruit_table", ModBlocks.RECRUIT_TABLE)
    @JvmField val BOWMAN_TABLE = blockItem("bowman_table", ModBlocks.BOWMAN_TABLE)
    @JvmField val SHIELDMAN_TABLE = blockItem("shieldman_table", ModBlocks.SHIELDMAN_TABLE)
    @JvmField val CROSSBOWMAN_TABLE = blockItem("crossbowman_table", ModBlocks.CROSSBOWMAN_TABLE)
    @JvmField val HORSEMAN_TABLE = blockItem("horseman_table", ModBlocks.HORSEMAN_TABLE)
    @JvmField val NOMAD_TABLE = blockItem("nomad_table", ModBlocks.NOMAD_TABLE)

    // Spawn eggs
    @JvmField val RECRUIT_SPAWN_EGG = spawnEgg("recruit_spawn_egg", ModEntityTypes.RECRUIT)
    @JvmField val RECRUIT_SHIELDMAN_SPAWN_EGG = spawnEgg("recruit_shieldman_spawn_egg", ModEntityTypes.RECRUIT_SHIELDMAN)
    @JvmField val BOWMAN_SPAWN_EGG = spawnEgg("bowman_spawn_egg", ModEntityTypes.BOWMAN)
    @JvmField val CROSSBOWMAN_SPAWN_EGG = spawnEgg("crossbowman_spawn_egg", ModEntityTypes.CROSSBOWMAN)
    @JvmField val HORSEMAN_SPAWN_EGG = spawnEgg("horseman_spawn_egg", ModEntityTypes.HORSEMAN)
    @JvmField val NOMAD_SPAWN_EGG = spawnEgg("nomad_spawn_egg", ModEntityTypes.NOMAD)
    @JvmField val VILLAGER_NOBLE_SPAWN_EGG = spawnEgg("villager_noble_spawn_egg", ModEntityTypes.VILLAGER_NOBLE)
    @JvmField val RECRUITS_TAB_KEY: ResourceKey<CreativeModeTab> = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.fromNamespaceAndPath(MOD_ID, "recruits")
    )
    @JvmField var RECRUITS_TAB: CreativeModeTab? = null

    @Suppress("UNCHECKED_CAST")
    private fun spawnEgg(name: String, entityType: EntityType<*>): Item = reg(name,
        SpawnEggItem(
            itemProps(name).component(
                DataComponents.ENTITY_DATA,
                TypedEntityData.of(entityType, CompoundTag())
            )
        )
    )

    private fun blockItem(name: String, block: Block): Item =
        reg(name, BlockItem(block, itemProps(name)))

    private fun itemProps(name: String): Item.Properties {
        val id = Identifier.fromNamespaceAndPath(MOD_ID, name)
        val key = ResourceKey.create(Registries.ITEM, id)
        return Item.Properties().setId(key)
    }

    private fun reg(name: String, item: Item): Item = Registry.register(
        BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name), item
    )

    fun register() {
        // FabricCreativeModeTab.builder() handles row/column placement automatically
        RECRUITS_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB, RECRUITS_TAB_KEY,
            FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.recruitsfabric.recruits"))
                .icon { ItemStack(RECRUIT_SPAWN_EGG) }
                .displayItems { _, output ->
                    output.accept(RECRUIT_SPAWN_EGG)
                    output.accept(RECRUIT_SHIELDMAN_SPAWN_EGG)
                    output.accept(BOWMAN_SPAWN_EGG)
                    output.accept(CROSSBOWMAN_SPAWN_EGG)
                    output.accept(HORSEMAN_SPAWN_EGG)
                    output.accept(NOMAD_SPAWN_EGG)
                    output.accept(VILLAGER_NOBLE_SPAWN_EGG)
                    output.accept(RECRUIT_TABLE)
                    output.accept(BOWMAN_TABLE)
                    output.accept(SHIELDMAN_TABLE)
                    output.accept(CROSSBOWMAN_TABLE)
                    output.accept(HORSEMAN_TABLE)
                    output.accept(NOMAD_TABLE)
                }
                .build()
        )
    }
}
