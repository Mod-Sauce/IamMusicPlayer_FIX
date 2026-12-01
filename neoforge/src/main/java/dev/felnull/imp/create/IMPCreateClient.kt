package dev.felnull.imp.create

import dev.architectury.registry.menu.MenuRegistry
import dev.felnull.imp.create.client.screen.MovingBoomboxScreen
import dev.felnull.imp.inventory.BoomboxMenu
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory

object IMPCreateClient {
    fun init() {
        MenuRegistry.registerScreenFactory<BoomboxMenu?, MovingBoomboxScreen?>(
            IMPCreate.MOVING_BOOMBOX_MENU.get()
        ) { abstractContainerMenu: BoomboxMenu?, inventory: Inventory?, component: Component? ->
            MovingBoomboxScreen(
                abstractContainerMenu,
                inventory,
                component
            )
        }
    }
}
