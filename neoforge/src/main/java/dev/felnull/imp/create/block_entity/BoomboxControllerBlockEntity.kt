package dev.felnull.imp.create.block_entity

import com.simibubi.create.Create
import dev.felnull.imp.block.BoomboxData.ContinuousType
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.block_entity.data.BoomboxControllerData
import dev.felnull.imp.create.block_entity.data.BoomboxControllerLinkable
import dev.felnull.imp.create.client.menu.BoomboxControllerMenu
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import org.modsauce.otyacraftenginerenewed.blockentity.OEBaseContainerBlockEntity

class BoomboxControllerBlockEntity(blockEntityType: BlockEntityType<*>?, blockPos: BlockPos, blockState: BlockState?) :
    OEBaseContainerBlockEntity(blockEntityType, blockPos, blockState) {

    private var items: NonNullList<ItemStack?> = NonNullList.withSize(0, ItemStack.EMPTY)

    // Backing field: assigned directly by load methods (no network rebuild / setChanged),
    // matching the original Java behaviour.
    private var controllerData = BoomboxControllerData(mutableListOf())

    // Generates getBoomboxControllerData() / setBoomboxControllerData(...) for Java callers.
    var boomboxControllerData: BoomboxControllerData
        get() = controllerData
        set(value) {
            controllerData = value
            rebuildNetwork()
            setChanged()
        }

    private var boomboxBlockEntity: BoomboxBlockEntity? = null

    private val linkCache: MutableMap<BoomboxControllerData.Signal?, BoomboxControllerLinkable> =
        HashMap()

    override fun getDefaultName(): Component {
        return Component.translatable("block.iammusicplayer.boombox_controller")
    }

    override fun getItems(): NonNullList<ItemStack?> {
        return items
    }

    override fun setItems(arg: NonNullList<ItemStack?>) {
        items = arg
    }

    override fun createMenu(i: Int, arg: Inventory): AbstractContainerMenu {
        return BoomboxControllerMenu(i, arg, blockPos, this)
    }

    override fun onDataPacket(
        connection: Connection,
        clientboundBlockEntityDataPacket: ClientboundBlockEntityDataPacket,
        lookupProvider: HolderLookup.Provider
    ) {
        loadToUpdateTag(clientboundBlockEntityDataPacket.tag, lookupProvider)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        controllerData = BoomboxControllerData.loadFromNbt(tag, "data")
    }

    override fun loadToUpdateTag(tag: CompoundTag?, registries: HolderLookup.Provider?) {
        super.loadToUpdateTag(tag, registries)
        controllerData = BoomboxControllerData.loadFromNbt(tag!!, "data")
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        BoomboxControllerData.saveToNbt(tag, controllerData, "data")
    }

    override fun saveToUpdateTag(tag: CompoundTag?, registries: HolderLookup.Provider?) {
        super.saveToUpdateTag(tag, registries)
        BoomboxControllerData.saveToNbt(tag!!, controllerData, "data")
    }

    fun removeSignal(index: Int) {
        if (index !in boomboxControllerData.signals!!.indices) return
        val l = boomboxControllerData.editableSignals
        l.removeAt(index)
        boomboxControllerData = BoomboxControllerData(l)
    }

    fun addSignal() {
        val l = boomboxControllerData.editableSignals
        l.add(BoomboxControllerData.Signal(ItemStack.EMPTY, ItemStack.EMPTY, BoomboxControllerData.Mode.NONE))
        boomboxControllerData = BoomboxControllerData(l)
    }

    fun editSignal(index: Int, signal: BoomboxControllerData.Signal?) {
        if (index !in boomboxControllerData.signals!!.indices) return
        val l = boomboxControllerData.editableSignals
        l[index] = signal
        boomboxControllerData = BoomboxControllerData(l)
    }

    override fun onInstruction(player: ServerPlayer?, name: String, data: CompoundTag): CompoundTag {
        val back = CompoundTag()
        when (name) {
            "add" -> addSignal()
            "remove" -> {
                if (data.contains("index")) removeSignal(data.getInt("index"))
            }

            "edit" -> {
                if (data.contains("index") && data.contains("signal")) editSignal(
                    data.getInt("index"),
                    BoomboxControllerData.Signal.loadFromNbt(data, "signal")
                )
            }
        }
        return back
    }

    fun getSignalPower(signal: BoomboxControllerData.Signal): Int {
        if (boomboxBlockEntity == null) return 0
        if (signal.mode.input) return 0
        when (signal.mode) {
            BoomboxControllerData.Mode.PLAYING -> {
                return if (boomboxBlockEntity!!.isPlaying) 15 else 0
            }

            else -> {}
        }
        return 0
    }

    fun onSignalPowered(signal: BoomboxControllerData.Signal) {
        if (boomboxBlockEntity == null) return
        if (!signal.mode.input) return
        when (signal.mode) {
            BoomboxControllerData.Mode.PLAY -> {
                boomboxBlockEntity!!.boomboxData.setMusicPosition(0)
                boomboxBlockEntity!!.boomboxData.isPlaying = true
            }

            BoomboxControllerData.Mode.STOP -> {
                boomboxBlockEntity!!.boomboxData.isPlaying = false
                boomboxBlockEntity!!.boomboxData.setMusicPosition(0)
            }

            BoomboxControllerData.Mode.PAUSE ->
                boomboxBlockEntity!!.boomboxData.isPlaying = !boomboxBlockEntity!!.isPlaying

            BoomboxControllerData.Mode.SWITCH_PLAY_MODE -> {
                val data = boomboxBlockEntity!!.boomboxData
                val types = ContinuousType.entries
                val current = data.continuousType

                data.setContinuousType(
                    types[(current.ordinal + 1) % types.size]
                )
            }

            BoomboxControllerData.Mode.NEXT -> {
                boomboxBlockEntity!!.clearLyric()
                boomboxBlockEntity!!.ringerPosition = 0
                boomboxBlockEntity!!.ringerEnd()
                boomboxBlockEntity!!.ringerRestart()
            }

            else -> {}
        }
    }

    fun rebuildNetwork() {
        if (level == null || level!!.isClientSide) return

        val handler = Create.REDSTONE_LINK_NETWORK_HANDLER

        for (link in linkCache.values) {
            handler.removeFromNetwork(level, link)
        }

        linkCache.clear()

        for (signal in boomboxControllerData.signals!!) {
            val link = getLink(signal)
            linkCache[signal] = link
            handler.addToNetwork(level, link)
        }
    }

    private fun getLink(signal: BoomboxControllerData.Signal?): BoomboxControllerLinkable {
        return linkCache.computeIfAbsent(
            signal
        ) { s: BoomboxControllerData.Signal? -> BoomboxControllerLinkable(this, s!!) }
    }

    override fun onLoad() {
        super.onLoad()
        rebuildNetwork()
    }

    fun hasLink(linkable: BoomboxControllerLinkable?): Boolean {
        return linkCache.containsValue(linkable)
    }

    companion object {
        @JvmStatic
        fun tick(
            level: Level?,
            blockPos: BlockPos,
            blockState: BlockState?,
            blockEntity: BoomboxControllerBlockEntity
        ) {
            if (level == null || level.isClientSide) return

            val handler = Create.REDSTONE_LINK_NETWORK_HANDLER
            for (link in blockEntity.linkCache.values) {
                handler.updateNetworkOf(level, link)
            }

            if (blockEntity.boomboxBlockEntity != null && blockEntity.boomboxBlockEntity!!.isRemoved) {
                blockEntity.boomboxBlockEntity = null
            }
//            if (blockEntity.boomboxBlockEntity == null && level.getBlockEntity(blockPos.above(1)) is BoomboxBlockEntity) TODO: THIS WAS A SELF ASSIGNMENT

            blockEntity.baseAfterTick()
        }
    }
}