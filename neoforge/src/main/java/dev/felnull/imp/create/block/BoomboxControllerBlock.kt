package dev.felnull.imp.create.block

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import dev.felnull.imp.create.IMPCreate
import dev.felnull.imp.create.block_entity.BoomboxControllerBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import org.modsauce.otyacraftenginerenewed.block.IContainerEntityBlock
import java.util.function.Function

class BoomboxControllerBlock(p: Properties) : BaseEntityBlock(p), IContainerEntityBlock, EntityBlock {
    override fun codec(): MapCodec<out BaseEntityBlock?> {
        return CODEC
    }

    override fun useItemOn(
        arg: ItemStack,
        arg2: BlockState,
        arg3: Level,
        arg4: BlockPos,
        arg5: Player,
        arg6: InteractionHand,
        arg7: BlockHitResult
    ): ItemInteractionResult {
        when (useContainer(arg2, arg3, arg4, arg5, arg6, arg7)) {
            InteractionResult.SUCCESS -> {
                return ItemInteractionResult.SUCCESS
            }

            InteractionResult.CONSUME -> {
                return ItemInteractionResult.CONSUME
            }

            InteractionResult.PASS -> {
                return super.useItemOn(arg, arg2, arg3, arg4, arg5, arg6, arg7)
            }
            else -> {}
        }
        return ItemInteractionResult.CONSUME
    }

    override fun newBlockEntity(arg: BlockPos, arg2: BlockState): BlockEntity {
        return BoomboxControllerBlockEntity(IMPCreate.BOOMBOX_CONTROLLER_BLOCK_ENTITY.get(), arg, arg2)
    }

    override fun <S : BlockEntity?> getTicker(
        level: Level,
        state: BlockState,
        entityType: BlockEntityType<S?>
    ): BlockEntityTicker<S?>? {
        return createTickerHelper(
            entityType,
            IMPCreate.BOOMBOX_CONTROLLER_BLOCK_ENTITY.get(),
            BoomboxControllerBlockEntity::tick
        )
    }

    override fun getRenderShape(arg: BlockState): RenderShape {
        return RenderShape.MODEL
    }

    companion object {
        private val CODEC: MapCodec<BoomboxControllerBlock?> =
            RecordCodecBuilder.mapCodec(Function { i: RecordCodecBuilder.Instance<BoomboxControllerBlock?>? ->
                i!!.group<Properties?>(
                    propertiesCodec()
                ).apply(i) { p: Properties? -> BoomboxControllerBlock(p!!) }
            })
    }
}
