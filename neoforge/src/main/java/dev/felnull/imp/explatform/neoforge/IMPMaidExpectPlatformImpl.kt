package dev.felnull.imp.explatform.neoforge

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.item.BoomboxItem
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack

object IMPMaidExpectPlatformImpl {
    fun tickMaid(entity: Entity?) {
        if (entity !is EntityMaid) {
            return
        }
        val inv = entity.getMaidInv()
        for (i in 0..<inv.getSlots()) {
            val item = inv.getStackInSlot(i)
            if (item.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, item, true)
        }
        var stack = entity.getMainHandItem()
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, stack, true)
        stack = entity.getOffhandItem()
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, stack, true)
    }

    fun getMaidBoombox(entity: Entity?): ItemStack {
        if (entity !is EntityMaid) {
            return ItemStack.EMPTY
        }
        val inv = entity.getMaidInv()
        for (i in 0..<inv.getSlots()) {
            val item = inv.getStackInSlot(i)
            if (item.`is`(IMPBlocks.BOOMBOX.get().asItem())) return item
        }
        var stack = entity.getMainHandItem()
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) return stack
        stack = entity.getOffhandItem()
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) return stack
        return ItemStack.EMPTY
    }
}
