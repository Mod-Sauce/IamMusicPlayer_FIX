package dev.felnull.imp.create.client.screen.widget

import dev.felnull.imp.create.block_entity.data.BoomboxControllerData
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.inventory.tooltip.TooltipComponent
import java.util.Optional

class FunctionSelectWidget(
    x: Int,
    y: Int,
    w: Int,
    h: Int,
    mode: BoomboxControllerData.Mode,
    private val onChange: Runnable
) : EditBox(Minecraft.getInstance().font, x, y, w, h, Component.empty()) {

    // Backing field: assigned directly by next/previous/setModeWithoutUpdate and the
    // constructor, so no onChange callback fires there (matches the Java behavior).
    private var currentMode: BoomboxControllerData.Mode = mode

    // Generates getMode() / setMode(...) for Java callers.
    // Setting through the property calls update(), like the original setMode().
    var mode: BoomboxControllerData.Mode
        get() = currentMode
        set(value) {
            currentMode = value
            update()
        }

    init {
        setEditable(false)
        setTooltip(null)
        setMaxLength(114514)
    }

    private fun next() {
        val items = BoomboxControllerData.Mode.entries
        val index = (items.indexOf(currentMode) + 1) % items.size
        currentMode = items[index]
        update()
        playSound()
    }

    private fun previous() {
        val items = BoomboxControllerData.Mode.entries
        var index = items.indexOf(currentMode) - 1

        if (index < 0) index = items.size - 1

        currentMode = items[index]
        update()
        playSound()
    }

    fun update() {
        value = currentMode.name
        onChange.run()
    }

    fun playSound() {
        Minecraft.getInstance().soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 2f))
    }

    override fun mouseScrolled(d: Double, e: Double, f: Double, g: Double): Boolean {
        if (g < 0.5f) next()
        if (g > -0.5f) previous()
        return true
    }

    override fun renderWidget(arg: GuiGraphics, m: Int, n: Int, f: Float) {
        super.renderWidget(arg, m, n, f)
        if (isHovered) {
            val list = ArrayList<Component?>()
            val title = Component.translatable("imp.text.boombox_controller.modes")
            list.add(title)
            for (entry in BoomboxControllerData.Mode.entries) {
                list.add(
                    Component.literal("> ").append(entry.name)
                        .withStyle(if (entry == currentMode) ChatFormatting.BOLD else ChatFormatting.RESET)
                )
            }
            arg.renderTooltip(Minecraft.getInstance().font, list, Optional.empty<TooltipComponent?>(), m, n)
        }
    }

    fun setModeWithoutUpdate(mode: BoomboxControllerData.Mode) {
        currentMode = mode
        value = mode.name
    }

    override fun onClick(mouseX: Double, mouseY: Double, button: Int) {
    }
}