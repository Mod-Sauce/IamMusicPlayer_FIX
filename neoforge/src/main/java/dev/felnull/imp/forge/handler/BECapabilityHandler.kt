package dev.felnull.imp.forge.handler

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.blockentity.CassetteDeckBlockEntity
import dev.felnull.imp.blockentity.IMPBlockEntities
import net.minecraft.core.Direction
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.ICapabilityProvider
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.wrapper.InvWrapper

@EventBusSubscriber(modid = IamMusicPlayer.MODID)
object BECapabilityHandler {
    @SubscribeEvent
    @JvmStatic
    fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        event.registerBlockEntity<IItemHandler?, Direction?, BoomboxBlockEntity?>(
            Capabilities.ItemHandler.BLOCK,
            IMPBlockEntities.BOOMBOX.get(),
            ICapabilityProvider { be: BoomboxBlockEntity?, d: Direction? -> InvWrapper(be)
            }
        )

        event.registerBlockEntity<IItemHandler?, Direction?, CassetteDeckBlockEntity?>(
            Capabilities.ItemHandler.BLOCK,
            IMPBlockEntities.CASSETTE_DECK.get(),
            ICapabilityProvider { be: CassetteDeckBlockEntity?, d: Direction? -> InvWrapper(be) }
        )
    }
}
