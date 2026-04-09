package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.SpawnEggItem
import net.minecraft.world.item.component.TypedEntityData
import net.minecraft.world.level.block.Block

object ModItems {

    // Block items
    val RECRUIT_TABLE = blockItem("recruit_table", ModBlocks.RECRUIT_TABLE)
    val BOWMAN_TABLE = blockItem("bowman_table", ModBlocks.BOWMAN_TABLE)
    val SHIELDMAN_TABLE = blockItem("shieldman_table", ModBlocks.SHIELDMAN_TABLE)
    val CROSSBOWMAN_TABLE = blockItem("crossbowman_table", ModBlocks.CROSSBOWMAN_TABLE)
    val HORSEMAN_TABLE = blockItem("horseman_table", ModBlocks.HORSEMAN_TABLE)
    val NOMAD_TABLE = blockItem("nomad_table", ModBlocks.NOMAD_TABLE)

    // Spawn eggs
    val RECRUIT_SPAWN_EGG = spawnEgg("recruit_spawn_egg", ModEntityTypes.RECRUIT)
    val RECRUIT_SHIELDMAN_SPAWN_EGG = spawnEgg("recruit_shieldman_spawn_egg", ModEntityTypes.RECRUIT_SHIELDMAN)
    val BOWMAN_SPAWN_EGG = spawnEgg("bowman_spawn_egg", ModEntityTypes.BOWMAN)
    val CROSSBOWMAN_SPAWN_EGG = spawnEgg("crossbowman_spawn_egg", ModEntityTypes.CROSSBOWMAN)
    val HORSEMAN_SPAWN_EGG = spawnEgg("horseman_spawn_egg", ModEntityTypes.HORSEMAN)
    val NOMAD_SPAWN_EGG = spawnEgg("nomad_spawn_egg", ModEntityTypes.NOMAD)
    val VILLAGER_NOBLE_SPAWN_EGG = spawnEgg("villager_noble_spawn_egg", ModEntityTypes.VILLAGER_NOBLE)

    @Suppress("UNCHECKED_CAST")
    private fun spawnEgg(name: String, entityType: EntityType<*>): Item = reg(name,
        SpawnEggItem(
            Item.Properties().component(
                DataComponents.ENTITY_DATA,
                TypedEntityData.of(entityType, CompoundTag()) as TypedEntityData<EntityType<*>>
            )
        )
    )

    private fun blockItem(name: String, block: Block): Item =
        reg(name, BlockItem(block, Item.Properties()))

    private fun reg(name: String, item: Item): Item = Registry.register(
        BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name), item
    )

    fun register() { /* items registered via field initialisation */ }
}
