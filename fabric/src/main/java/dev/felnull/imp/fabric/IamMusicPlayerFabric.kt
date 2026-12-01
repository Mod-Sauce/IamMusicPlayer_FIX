package dev.felnull.imp.fabric

import dev.felnull.imp.IamMusicPlayer
import net.fabricmc.api.ModInitializer

class IamMusicPlayerFabric : ModInitializer {
    override fun onInitialize() {
        IamMusicPlayer.init()
        IamMusicPlayer.setup()
    }
}
