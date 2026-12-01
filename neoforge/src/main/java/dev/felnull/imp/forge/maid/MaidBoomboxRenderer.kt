package dev.felnull.imp.forge.maid

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid
import com.mojang.blaze3d.vertex.PoseStack
import dev.felnull.imp.block.BoomboxBlock
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.client.renderer.blockentity.BoomboxBlockEntityRenderer
import dev.felnull.imp.item.BoomboxItem
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.Sheets
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.Direction
import net.minecraft.world.entity.Mob
import net.neoforged.neoforge.client.model.data.ModelData
import java.util.function.Consumer

object MaidBoomboxRenderer {
    @JvmStatic
    fun renderBoombox(
        poseStack: PoseStack,
        bufferIn: MultiBufferSource,
        packedLightIn: Int,
        mob: Mob?,
        partialTicks: Float,
        rotateFunction: Consumer<PoseStack?>,
        scaleFunction: Consumer<PoseStack?>
    ): Boolean {
        if (Minecraft.getInstance().level == null) return false
        val maid = IMaid.convert(mob) ?: return false
        val stack = maid.backpackShowItem
        if (!stack.`is`(IMPBlocks.BOOMBOX.get().asItem())) return false
        val handleRaised = 1f - BoomboxItem.getTransferProgress(stack, partialTicks)
        val r = Minecraft.getInstance().level!!.registryAccess()
        val vc = ItemRenderer.getFoilBufferDirect(bufferIn, Sheets.cutoutBlockSheet(), true, stack.hasFoil())
        val blockState = IMPBlocks.BOOMBOX.get().defaultBlockState()
            .setValue<Direction?, Direction?>(BoomboxBlock.FACING, Direction.SOUTH)
        poseStack.pushPose()
        rotateFunction.accept(poseStack)
        scaleFunction.accept(poseStack)
        poseStack.translate(-0.5f, 0.625f, -0.5f)
        Minecraft.getInstance().blockRenderer.renderSingleBlock(
            blockState,
            poseStack,
            bufferIn,
            packedLightIn,
            OverlayTexture.NO_OVERLAY,
            ModelData.EMPTY,
            null
        )
        BoomboxBlockEntityRenderer.renderBoombox(
            poseStack,
            bufferIn,
            Direction.SOUTH,
            packedLightIn,
            OverlayTexture.NO_OVERLAY,
            partialTicks,
            BoomboxItem.getData(stack, r),
            handleRaised,
            vc
        )
        poseStack.popPose()
        return true
    }
}
