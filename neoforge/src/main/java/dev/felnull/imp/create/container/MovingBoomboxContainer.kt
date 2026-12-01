package dev.felnull.imp.create.container

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.ringer.MovingBoomboxRinger
import net.minecraft.core.BlockPos
import net.minecraft.world.SimpleContainer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

class MovingBoomboxContainer(count: Int, private val entity: AbstractContraptionEntity?, private val pos: BlockPos?) :
    SimpleContainer(count) {
    override fun getItem(i: Int): ItemStack {
        val be =
            MovingBoomboxRinger.getBoomboxEntity(pos, entity!!) ?: return ItemStack.EMPTY
        return be.getItem(i)
    }

    override fun setItem(i: Int, arg: ItemStack) {
        super.setItem(i, arg)
        val be: BoomboxBlockEntity =
            MovingBoomboxRinger.getBoomboxEntity(pos, entity!!) ?: return
        be.setItem(i, arg)
    }

    override fun setChanged() {
        super.setChanged()
        val be =
            MovingBoomboxRinger.getBoomboxEntity(pos, entity!!) ?: return
        be.setChanged()
    }

    companion object {
        fun create(count: Int, level: Level, localPos: BlockPos?, entityID: Int): SimpleContainer {
            val abstractContraptionEntity = level.getEntity(entityID)
            if (abstractContraptionEntity is AbstractContraptionEntity) return MovingBoomboxContainer(
                count,
                abstractContraptionEntity,
                localPos
            )
            return SimpleContainer(count)
        }
    }
}
