package dev.felnull.imp.fabric.client

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.client.IamMusicPlayerClient
import dev.felnull.specialmodelloader.api.event.SpecialModelLoaderEvents
import dev.felnull.specialmodelloader.api.event.SpecialModelLoaderEvents.LoadScope
import net.fabricmc.api.ClientModInitializer
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import java.util.function.BiPredicate

class IamMusicPlayerClientFabric : ClientModInitializer {
    override fun onInitializeClient() {
        IamMusicPlayerClient.init()
        //        SpecialModelLoaderEvents.LOAD_SCOPE.register(loc -> IamMusicPlayer.MODID.equals(loc));
        SpecialModelLoaderEvents.LOAD_SCOPE.register(LoadScope { BiPredicate { resourceManager: ResourceManager?, location: ResourceLocation? -> IamMusicPlayer.MODID == location!!.namespace } })
    }
}
