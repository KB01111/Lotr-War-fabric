package com.recruitsfabric.block

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.init.ModEntityTypes
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.level.Level

enum class RecruitTableType(
    val blockPath: String,
    val price: Int
) {
    RECRUIT("recruit_table", 5),
    SHIELDMAN("shieldman_table", 7),
    BOWMAN("bowman_table", 6),
    CROSSBOWMAN("crossbowman_table", 8),
    HORSEMAN("horseman_table", 10),
    NOMAD("nomad_table", 11);

    fun entityType(): EntityType<out AbstractRecruitEntity> = when (this) {
        RECRUIT -> ModEntityTypes.RECRUIT
        SHIELDMAN -> ModEntityTypes.RECRUIT_SHIELDMAN
        BOWMAN -> ModEntityTypes.BOWMAN
        CROSSBOWMAN -> ModEntityTypes.CROSSBOWMAN
        HORSEMAN -> ModEntityTypes.HORSEMAN
        NOMAD -> ModEntityTypes.NOMAD
    }

    fun createRecruit(level: Level): AbstractRecruitEntity? =
        entityType().create(level, EntitySpawnReason.MOB_SUMMONED) as? AbstractRecruitEntity

    val blockTranslationKey: String
        get() = "block.recruitsfabric.$blockPath"
}
