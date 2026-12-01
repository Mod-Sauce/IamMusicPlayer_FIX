package dev.felnull.imp.create.client.screen.widget

import com.mojang.blaze3d.systems.RenderSystem
import dev.felnull.imp.IamMusicPlayer
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.renderer.RenderType
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import org.modsauce.otyacraftenginerenewed.client.util.OERenderUtils

class FitterSlotWidget(x: Int, y: Int, onChange: Runnable) : AbstractWidget(x, y, 18, 18, Component.empty()) {
    var itemStack: ItemStack = ItemStack.EMPTY
    private val onChange: Runnable

    init {
        fgColor = -2130706433
        this.onChange = onChange
    }

    override fun renderWidget(guiGraphics: GuiGraphics, mx: Int, my: Int, d: Float) {
        OERenderUtils.drawTexture(
            BG_TEXTURE,
            guiGraphics.pose(),
            x.toFloat(),
            y.toFloat(),
            380f,
            0f,
            18f,
            18f,
            512f,
            256f
        )
        guiGraphics.renderItem(itemStack, x + 1, y + 1)
        if (isHovered()) {
            RenderSystem.enableBlend()
            guiGraphics.fill(RenderType.GUI_OVERLAY, x + 1, y + 1, x + 17, y + 17, fgColor)
            RenderSystem.disableBlend()
        }
    }

    override fun updateWidgetNarration(output: NarrationElementOutput) {
    }

    override fun onClick(mouseX: Double, mouseY: Double, button: Int) {
        if (Minecraft.getInstance().player == null) return
        val carried = Minecraft.getInstance().player!!.containerMenu.carried
        if (carried.isEmpty) itemStack = ItemStack.EMPTY
        else itemStack = carried.copyWithCount(1)
        onChange.run()
    }

    companion object {
        val BG_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
            IamMusicPlayer.MODID,
            "textures/gui/container/boombox_controller/boombox_controller_base.png"
        )
    }
}
