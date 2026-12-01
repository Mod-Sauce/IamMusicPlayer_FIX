package dev.felnull.imp.forge

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.create.IMPCreate
import dev.felnull.imp.integration.CreateIntegration
import dev.felnull.imp.integration.NetMusicListIntegration
import dev.felnull.imp.netmusiclist.IMPNetMusicList.init
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import java.util.function.Consumer

@Mod(IamMusicPlayer.MODID)
class IamMusicPlayerForge(eventBus: IEventBus) {
    init {
        IMPCriteriaTriggersNeoForge.registry(eventBus)
        IamMusicPlayer.init()

        if (CreateIntegration.INSTANCE.isEnable) IMPCreate.init(eventBus)
        if (NetMusicListIntegration.INSTANCE.isEnable) init()

        eventBus.addListener<FMLCommonSetupEvent?> { e: FMLCommonSetupEvent? -> this.setup(e) }
    }

    private fun setup(e: FMLCommonSetupEvent?) {
        IamMusicPlayer.setup()
    }
}
