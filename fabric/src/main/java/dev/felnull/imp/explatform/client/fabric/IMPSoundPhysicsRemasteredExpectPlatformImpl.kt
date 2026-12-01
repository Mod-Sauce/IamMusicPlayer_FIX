package dev.felnull.imp.explatform.client.fabric

import com.sonicether.soundphysics.SoundPhysics
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object IMPSoundPhysicsRemasteredExpectPlatformImpl {
    private val LOGGER: Logger = LogManager.getLogger(
        IMPSoundPhysicsRemasteredExpectPlatformImpl::class.java
    )

    @JvmStatic
    fun setDefaultEnvironment(sourceID: Int) {
        SoundPhysics.setDefaultEnvironment(sourceID)
    }

    fun setLastSoundCategoryAndName(
        sc: SoundSource?,
        name: ResourceLocation?
    ) {
        try {
            SoundPhysics.setLastSoundCategoryAndName(sc, name)
        } catch (e: NoSuchMethodError) {
            LOGGER.error("Failed to load soundphysics intigration, due to: $e")
        }
    }

    fun onPlaySound(
        posX: Double,
        posY: Double,
        posZ: Double,
        sourceID: Int
    ) {
        SoundPhysics.onPlaySound(posX, posY, posZ, sourceID)
    }
}
