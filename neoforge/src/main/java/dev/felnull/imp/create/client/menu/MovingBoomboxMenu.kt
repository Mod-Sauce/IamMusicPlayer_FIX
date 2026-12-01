package dev.felnull.imp.create.client.menu

import dev.felnull.imp.create.IMPCreate
import dev.felnull.imp.inventory.BoomboxMenu
import dev.felnull.imp.inventory.slot.AntennaSlot
import dev.felnull.imp.inventory.slot.CassetteTapeSlot
import net.minecraft.core.BlockPos
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import org.modsauce.otyacraftenginerenewed.item.location.PlayerItemLocation

class MovingBoomboxMenu(
    i: Int,
    playerInventory: Inventory?,
    container: Container?,
    pos: BlockPos?,
    itemStack: ItemStack?,
    location: PlayerItemLocation?,
    val entityID: Int
) : BoomboxMenu(IMPCreate.MOVING_BOOMBOX_MENU.get(), i, playerInventory, container, pos, itemStack, location) {
    override fun setSlot() {
        this.addSlot(CassetteTapeSlot(container, 0, 183, 98))
        this.addSlot(AntennaSlot(container, 1, 183, 124))
    }

    override fun setItem(i: Int, j: Int, arg: ItemStack) {
        super.setItem(i, j, arg)
    }
}
