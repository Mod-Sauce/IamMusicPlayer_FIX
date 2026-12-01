package dev.felnull.imp.explatform.fabric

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
        val inv = entity.maidInv
        for (i in 0..<inv.slots) {
            val item = inv.getStackInSlot(i)
            if (item.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, item, true)
        }
        var stack = entity.mainHandItem
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, stack, true)
        stack = entity.offhandItem
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) BoomboxItem.tick(entity.level(), entity, stack, true)
    }

    @JvmStatic
    fun getMaidBoombox(entity: Entity?): ItemStack {
        if (entity !is EntityMaid) {
            return ItemStack.EMPTY
        }
        val inv = entity.maidInv
        for (i in 0..<inv.slots) {
            val item = inv.getStackInSlot(i)
            if (item.`is`(IMPBlocks.BOOMBOX.get().asItem())) return item
        }
        var stack = entity.mainHandItem
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) return stack
        stack = entity.offhandItem
        if (stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) return stack
        return ItemStack.EMPTY
    }
}
