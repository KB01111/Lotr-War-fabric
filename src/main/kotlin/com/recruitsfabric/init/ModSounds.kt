package com.recruitsfabric.init

import com.recruitsfabric.RecruitsFabric.MOD_ID
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvent

object ModSounds {
    @JvmField val RECRUIT_HURT: SoundEvent = reg("recruit.hurt")
    @JvmField val RECRUIT_DEATH: SoundEvent = reg("recruit.death")
    @JvmField val RECRUIT_AMBIENT: SoundEvent = reg("recruit.ambient")

    private fun reg(name: String): SoundEvent {
        val id = Identifier.fromNamespaceAndPath(MOD_ID, name)
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id))
    }

    fun register() { /* sound events registered via field initialisation */ }
}
