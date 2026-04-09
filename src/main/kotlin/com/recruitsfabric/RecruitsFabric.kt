package com.recruitsfabric

import com.recruitsfabric.init.ModBlocks
import com.recruitsfabric.init.ModEntityTypes
import com.recruitsfabric.init.ModItems
import com.recruitsfabric.init.ModMenuTypes
import com.recruitsfabric.init.ModSounds
import com.recruitsfabric.network.ModPayloads
import net.fabricmc.api.ModInitializer
import org.slf4j.LoggerFactory

object RecruitsFabric : ModInitializer {
    const val MOD_ID = "recruitsfabric"
    val logger = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        logger.info("Recruits Fabric initializing...")
        ModEntityTypes.register()
        ModBlocks.register()
        ModItems.register()
        ModMenuTypes.register()
        ModSounds.register()
        ModPayloads.registerServer()
        logger.info("Recruits Fabric ready.")
    }
}
