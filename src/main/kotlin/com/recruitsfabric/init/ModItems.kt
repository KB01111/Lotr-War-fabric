package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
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

    @Suppress("UNCHECKED_CAST")
    private fun spawnEgg(name: String, entityType: EntityType<*>): Item = reg(name,
        SpawnEggItem(
            itemProps(name).component(
                DataComponents.ENTITY_DATA,
                TypedEntityData.of(entityType, CompoundTag()) as TypedEntityData<EntityType<*>>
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
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register { entries: FabricCreativeModeTabOutput ->
            entries.accept(RECRUIT_TABLE)
            entries.accept(SHIELDMAN_TABLE)
            entries.accept(BOWMAN_TABLE)
            entries.accept(CROSSBOWMAN_TABLE)
            entries.accept(HORSEMAN_TABLE)
            entries.accept(NOMAD_TABLE)
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register { entries: FabricCreativeModeTabOutput ->
            entries.accept(RECRUIT_SPAWN_EGG)
            entries.accept(RECRUIT_SHIELDMAN_SPAWN_EGG)
            entries.accept(BOWMAN_SPAWN_EGG)
            entries.accept(CROSSBOWMAN_SPAWN_EGG)
            entries.accept(HORSEMAN_SPAWN_EGG)
            entries.accept(NOMAD_SPAWN_EGG)
            entries.accept(VILLAGER_NOBLE_SPAWN_EGG)
        }
    }
}
