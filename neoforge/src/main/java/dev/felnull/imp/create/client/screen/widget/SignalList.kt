package dev.felnull.imp.create.client.screen.widget

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.create.block_entity.data.BoomboxControllerData
import dev.felnull.imp.create.client.screen.widget.SignalList.SignalListEntry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import org.modsauce.otyacraftenginerenewed.client.util.OERenderUtils
import java.util.function.Consumer

class SignalList(x: Int, y: Int, w: Int, h: Int, onSelected: Consumer<BoomboxControllerData.Signal?>) :
    ObjectSelectionList<SignalListEntry?>(Minecraft.getInstance(), w, h, y, 25) {
    val signalConsumer: Consumer<BoomboxControllerData.Signal?>

    init {
        this.x = x
        this.y = y
        this.signalConsumer = onSelected
    }

    fun setData(data: BoomboxControllerData?) {
        val oldSelected = selected
        val needChangeSelect = data?.editableSignals?.size != children().size
        val index = this.selectedIndex

        clearEntries()

        for (signal in data?.signals!!) {
            addEntry(SignalListEntry.create(signal))
        }

        if (oldSelected == null) return

        if (!needChangeSelect) {
            setSelected(children()[index])
            return
        }

        for (child in children()) {
            if (child is SignalListEntry) {
                if (child.signal == oldSelected.signal) {
                    setSelected(child)
                    break
                }
            }
        }
    }

    class SignalListEntry(var signal: BoomboxControllerData.Signal) : Entry<SignalListEntry?>() {
//        constructor(signal: BoomboxControllerData.Signal?) : this(signal)

        companion object {
            fun create(signal: BoomboxControllerData.Signal?) =
                SignalListEntry(requireNotNull(signal))
        }



//        constructor(signal: BoomboxControllerData.Signal?) : this(signal)

        override fun getNarration(): Component {
            return Component.empty()
        }

        override fun render(
            guiGraphics: GuiGraphics,
            index: Int,
            top: Int,
            left: Int,
            width: Int,
            height: Int,
            mouseX: Int,
            mouseY: Int,
            hovering: Boolean,
            partialTick: Float
        ) {
            OERenderUtils.drawTexture(
                BG_TEXTURE,
                guiGraphics.pose(),
                (left + 10).toFloat(),
                (top + 1).toFloat(),
                380f,
                0f,
                18f,
                18f,
                512f,
                256f
            )
            OERenderUtils.drawTexture(
                BG_TEXTURE,
                guiGraphics.pose(),
                (left + 10 + 18).toFloat(),
                (top + 1).toFloat(),
                380f,
                0f,
                18f,
                18f,
                512f,
                256f
            )
            guiGraphics.renderFakeItem(signal.left, left + 11, top + 2)
            guiGraphics.renderFakeItem(signal.right, left + 11 + 18, top + 2)

            if (signal.mode != BoomboxControllerData.Mode.NONE) OERenderUtils.drawTexture(
                BG_TEXTURE, guiGraphics.pose(), (left + 70).toFloat(), (top + 1).toFloat(),
                (if (signal.mode.input) 380 + 19 else 380 + 19 + 19).toFloat(),
                0f, 18f, 18f, 512f, 256f
            )

            val text = signal.mode.name
            val font = Minecraft.getInstance().font
            guiGraphics.drawString(
                font,
                text,
                left + width - font.width(text) - 16,
                top + height / 2 - font.lineHeight / 2,
                -0x1,
                false
            )
        }
    }

    override fun renderListBackground(guiGraphics: GuiGraphics) {}

    override fun getScrollbarPosition(): Int {
        return x + width - 6
    }

    val selectedIndex: Int
        get() = children().indexOf(selected)

    override fun setSelected(arg: SignalListEntry?) {
        val old = selected
        super.setSelected(arg)
        if (old === selected) return
        if (arg != null) {
            signalConsumer.accept(arg.signal)
        } else signalConsumer.accept(null)
    }

    companion object {
        val BG_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
            IamMusicPlayer.MODID,
            "textures/gui/container/boombox_controller/boombox_controller_base.png"
        )
    }
}
