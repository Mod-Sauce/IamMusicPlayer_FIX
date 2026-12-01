package dev.felnull.imp.create.pointType

import com.simibubi.create.api.registry.CreateBuiltInRegistries
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType
import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

object IMPPointTypes {
    init {
        Registry.register<ArmInteractionPointType?, BoomboxType?>(
            CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE,
            ResourceLocation.fromNamespaceAndPath(IamMusicPlayer.MODID, "boombox"),
            BoomboxType()
        )
    }

    fun init() {}
    class BoomboxType : ArmInteractionPointType() {
        override fun canCreatePoint(level: Level?, blockPos: BlockPos?, blockState: BlockState): Boolean {
            return blockState.`is`(IMPBlocks.BOOMBOX)
        }

        override fun createPoint(level: Level?, blockPos: BlockPos?, blockState: BlockState?): ArmInteractionPoint {
            return BoomboxArmInteractionPoint(this, level, blockPos, blockState)
        }

        class BoomboxArmInteractionPoint(
            type: ArmInteractionPointType?,
            level: Level?,
            pos: BlockPos?,
            state: BlockState?
        ) : ArmInteractionPoint(type, level, pos, state) {
            override fun insert(armBlockEntity: ArmBlockEntity?, stack: ItemStack, simulate: Boolean): ItemStack? {
                val be = level.getBlockEntity(pos)
                if (be !is BoomboxBlockEntity) return stack
                if (!be.canPlaceItem(0, stack)) return stack
                if (simulate) return ItemStack.EMPTY

                be.setChanged()
                be.setItem(0, stack)
                if (!stack.isEmpty) {
                    be.boomboxData.setMusicPosition(0)
                    be.boomboxData.isPlaying = true
                }
                return ItemStack.EMPTY
            }

            override fun extract(
                armBlockEntity: ArmBlockEntity?,
                slot: Int,
                amount: Int,
                simulate: Boolean
            ): ItemStack {
                val be = level.getBlockEntity(pos)
                if (be !is BoomboxBlockEntity) return ItemStack.EMPTY
                if (slot != 0) return ItemStack.EMPTY
                if (be.getItem(0).isEmpty) return ItemStack.EMPTY
                if (simulate) return be.getItem(0)
                be.setChanged()
                return be.removeItem(0, amount)
            }

            override fun getSlotCount(armBlockEntity: ArmBlockEntity?): Int {
                return 1
            }
        }
    }
}
