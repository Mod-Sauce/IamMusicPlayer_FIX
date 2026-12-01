package dev.felnull.imp.create.client.screen

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.create.block_entity.BoomboxControllerBlockEntity
import dev.felnull.imp.create.block_entity.data.BoomboxControllerData
import dev.felnull.imp.create.client.menu.BoomboxControllerMenu
import dev.felnull.imp.create.client.screen.widget.FitterSlotWidget
import dev.felnull.imp.create.client.screen.widget.FunctionSelectWidget
import dev.felnull.imp.create.client.screen.widget.SignalList
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.Button
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Inventory
import org.modsauce.otyacraftenginerenewed.client.gui.screen.OEBEContainerBasedScreen
import java.util.UUID

class BoomboxControllerScreen(
    abstractContainerMenu: BoomboxControllerMenu,
    inventory: Inventory,
    component: Component
) : OEBEContainerBasedScreen<BoomboxControllerMenu>(abstractContainerMenu, inventory, component) {

    companion object {
        @JvmField
        val BG_TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
            IamMusicPlayer.MODID,
            "textures/gui/container/boombox_controller/boombox_controller_base.png"
        )

        @JvmField
        val EGG_TITLE: Component = Component.translatable("block.iammusicplayer.boombox_controller.egg")

        @JvmField
        val GLY: UUID = UUID.fromString("91bd580f-5f17-4e30-872f-2e480dd9a220")
    }

    lateinit var signalList: SignalList
    lateinit var removeButton: AbstractButton
    lateinit var addButton: AbstractButton
    lateinit var fitterSlotLeft: FitterSlotWidget
    lateinit var fitterSlotRight: FitterSlotWidget
    lateinit var functionSelectWidget: FunctionSelectWidget

    private var data: BoomboxControllerData? = null

    private var isEgg = false

    init {
        imageWidth = 380
        imageHeight = 176
        bgTextureWidth = 512
        bgTextureHeight = 256
        titleLabelX = 213
        inventoryLabelX = 213
        inventoryLabelY += 10

        if (Minecraft.getInstance().gameProfile.id == GLY) {
            isEgg = true
        }
    }

    override fun init() {
        super.init()

        (blockEntity as? BoomboxControllerBlockEntity)?.let {
            data = it.boomboxControllerData
        }

        signalList = SignalList(leftPos + 6, topPos + 6, 202, 164) { onSelect(it!!) }
        signalList.setData(data)
        addRenderableWidget(signalList)

        removeButton = Button.builder(Component.translatable("imp.text.boombox_controller.delete")) { remove() }
            .pos(leftPos + 216 + 18 + 5, topPos + 47)
            .size(130 / 2, 20)
            .build()
        addButton = Button.builder(Component.translatable("imp.text.boombox_controller.add")) { add() }
            .pos(leftPos + 216 + 18 + 5 + 130 / 2, topPos + 47)
            .size(130 / 2, 20)
            .build()

        fitterSlotLeft = FitterSlotWidget(leftPos + 216, topPos + 50 - 18) { edit() }
        fitterSlotLeft.setFGColor(0x55FF0000)
        fitterSlotRight = FitterSlotWidget(leftPos + 216, topPos + 50) { edit() }
        fitterSlotRight.setFGColor(0x550000FF)
        functionSelectWidget = FunctionSelectWidget(
            leftPos + 216 + 18 + 5, topPos + 50 - 18, 130, 13,
            BoomboxControllerData.Mode.NONE
        ) { edit() }

        addRenderableWidget(removeButton)
        addRenderableWidget(addButton)
        addRenderableWidget(fitterSlotLeft)
        addRenderableWidget(fitterSlotRight)
        addRenderableWidget(functionSelectWidget)
    }

    override fun render(guiGraphics: GuiGraphics, i: Int, j: Int, f: Float) {
        val selected = signalList.selected != null
        removeButton.active = selected
        fitterSlotLeft.visible = selected
        fitterSlotRight.visible = selected
        functionSelectWidget.visible = selected
        super.render(guiGraphics, i, j, f)
    }

    override fun getBackGrandTexture(): ResourceLocation = BG_TEXTURE

    override fun renderLabels(arg: GuiGraphics, i: Int, j: Int) {
        arg.drawString(font, if (isEgg) EGG_TITLE else title, titleLabelX, titleLabelY, 4210752, false)
        arg.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false)
    }

    override fun onInstructionReturn(name: String, data: CompoundTag) {
        super.onInstructionReturn(name, data)
//        if (blockEntity is BoomboxControllerBlockEntity)
//            this.data = blockEntity.boomboxControllerData
//        signalList.setData(this.data)
    }

    fun remove() {
        val tag = CompoundTag()
        tag.putInt("index", signalList.selectedIndex)
        instruction("remove", tag)
        (blockEntity as? BoomboxControllerBlockEntity)?.let {
            it.removeSignal(signalList.selectedIndex)
            data = it.boomboxControllerData
            signalList.setData(data)
        }
    }

    fun add() {
        instruction("add", CompoundTag())
        (blockEntity as? BoomboxControllerBlockEntity)?.let {
            it.addSignal()
            data = it.boomboxControllerData
            signalList.setData(data)
        }
    }

    fun edit() {
        if (signalList.selected == null) return
        val index = signalList.selectedIndex
        val tag = CompoundTag()
        val s = BoomboxControllerData.Signal(
            fitterSlotLeft.itemStack,
            fitterSlotRight.itemStack,
            functionSelectWidget.mode
        )
        tag.putInt("index", index)
        BoomboxControllerData.Signal.saveToNbt(tag, s, "signal")
        instruction("edit", tag)
        (blockEntity as? BoomboxControllerBlockEntity)?.let {
            it.editSignal(index, s)
            data = it.boomboxControllerData
            signalList.setData(data)
        }
    }

    fun onSelect(signal: BoomboxControllerData.Signal) {
        fitterSlotLeft.itemStack = signal.left
        fitterSlotRight.itemStack = signal.right
        functionSelectWidget.setModeWithoutUpdate(signal.mode)
    }
}