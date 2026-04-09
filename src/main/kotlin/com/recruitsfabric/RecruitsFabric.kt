package com.recruitsfabric

import net.fabricmc.api.ModInitializer
import org.slf4j.LoggerFactory

object RecruitsFabric : ModInitializer {
    const val MOD_ID = "recruitsfabric"
    val logger = LoggerFactory.getLogger(MOD_ID)

    override fun onInitialize() {
        logger.info("Recruits Fabric initializing...")
        // Registration calls will be added here as each system is implemented
    }
}
