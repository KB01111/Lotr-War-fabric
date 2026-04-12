package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import com.recruitsfabric.entity.*
import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory

object ModEntityTypes {

    @JvmField val RECRUIT: EntityType<RecruitEntity> = register("recruit", MobCategory.CREATURE, ::RecruitEntity)
    @JvmField val RECRUIT_SHIELDMAN: EntityType<RecruitShieldmanEntity> = register("recruit_shieldman", MobCategory.CREATURE, ::RecruitShieldmanEntity)
    @JvmField val BOWMAN: EntityType<BowmanEntity> = register("bowman", MobCategory.CREATURE, ::BowmanEntity)
    @JvmField val CROSSBOWMAN: EntityType<CrossBowmanEntity> = register("crossbowman", MobCategory.CREATURE, ::CrossBowmanEntity)
    @JvmField val HORSEMAN: EntityType<HorsemanEntity> = register("horseman", MobCategory.CREATURE, ::HorsemanEntity)
    @JvmField val NOMAD: EntityType<NomadEntity> = register("nomad", MobCategory.CREATURE, ::NomadEntity)
    @JvmField val VILLAGER_NOBLE: EntityType<VillagerNobleEntity> = register("villager_noble", MobCategory.CREATURE, ::VillagerNobleEntity)

    private fun <T : net.minecraft.world.entity.Entity> register(
        name: String,
        category: MobCategory,
        factory: EntityType.EntityFactory<T>
    ): EntityType<T> {
        val id = Identifier.fromNamespaceAndPath(MOD_ID, name)
        val key = ResourceKey.create(Registries.ENTITY_TYPE, id)
        return Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id,
            EntityType.Builder.of(factory, category)
                .sized(0.6f, 1.95f)
                .clientTrackingRange(10)
                .build(key)
        )
    }

    fun register() {
        FabricDefaultAttributeRegistry.register(RECRUIT, RecruitEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(RECRUIT_SHIELDMAN, RecruitShieldmanEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(BOWMAN, BowmanEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(CROSSBOWMAN, CrossBowmanEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(HORSEMAN, HorsemanEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(NOMAD, NomadEntity.createAttributes())
        FabricDefaultAttributeRegistry.register(VILLAGER_NOBLE, VillagerNobleEntity.createAttributes())
    }
}
