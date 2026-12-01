package dev.felnull.imp.forge.client.handler

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.client.IamMusicPlayerClient
import dev.felnull.imp.client.gui.screen.BoomboxScreen
import dev.felnull.imp.client.gui.screen.CassetteDeckScreen
import dev.felnull.imp.client.gui.screen.MusicManagerScreen
import dev.felnull.imp.create.IMPCreate
import dev.felnull.imp.create.IMPCreateClient
import dev.felnull.imp.create.client.screen.BoomboxControllerScreen
import dev.felnull.imp.create.client.screen.MovingBoomboxScreen
import dev.felnull.imp.integration.CreateIntegration
import dev.felnull.imp.inventory.IMPMenus.BOOMBOX
import dev.felnull.imp.inventory.IMPMenus.CASSETTE_DECK
import dev.felnull.imp.inventory.IMPMenus.MUSIC_MANAGER
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent

@EventBusSubscriber(modid = IamMusicPlayer.MODID, value = [Dist.CLIENT])
object ClientBusHandler {

    @JvmStatic
    @SubscribeEvent
    fun onClientSetup(event: FMLClientSetupEvent) {
        IamMusicPlayerClient.init()

        if (CreateIntegration.INSTANCE.isEnable) {
            IMPCreateClient.init()
        }
    }

    @JvmStatic
    @SubscribeEvent
    fun onRegisterMenuScreens(event: RegisterMenuScreensEvent) {
        event.register(MUSIC_MANAGER.get(), ::MusicManagerScreen)
        event.register(CASSETTE_DECK.get(), ::CassetteDeckScreen)
        event.register(BOOMBOX.get(), ::BoomboxScreen)

        if (CreateIntegration.INSTANCE.isEnable) {
            event.register(IMPCreate.MOVING_BOOMBOX_MENU.get()!!, ::MovingBoomboxScreen)
            event.register(IMPCreate.BOOMBOX_CONTROLLER_MENU.get()!!, ::BoomboxControllerScreen)
        }
    }
}