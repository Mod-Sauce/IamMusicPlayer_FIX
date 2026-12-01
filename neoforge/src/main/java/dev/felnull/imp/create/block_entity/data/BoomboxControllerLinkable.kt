package dev.felnull.imp.create.block_entity.data

import com.simibubi.create.content.redstone.link.IRedstoneLinkable
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler
import dev.felnull.imp.create.block_entity.BoomboxControllerBlockEntity
import net.createmod.catnip.data.Couple
import net.minecraft.core.BlockPos

class BoomboxControllerLinkable(
    private val blockEntity: BoomboxControllerBlockEntity,
    private val signal: BoomboxControllerData.Signal
) : IRedstoneLinkable {
    private var lastPower = -1

    override fun getTransmittedStrength(): Int {
        if (signal.mode == BoomboxControllerData.Mode.NONE) return 0
        if (isListening) return 0
        return blockEntity.getSignalPower(signal)
    }

    override fun setReceivedStrength(i: Int) {
        if (signal.mode == BoomboxControllerData.Mode.NONE) return
        if (i == 0) {
            lastPower = -1
            return
        }
        if (i != lastPower) {
            blockEntity.onSignalPowered(signal)
        }
        lastPower = i
    }

    override fun isListening(): Boolean {
        return signal.mode.input
    }

    override fun isAlive(): Boolean {
        return !blockEntity.isRemoved && blockEntity.hasLink(this)
    }

    override fun getNetworkKey(): Couple<RedstoneLinkNetworkHandler.Frequency?> {
        return Couple.create<RedstoneLinkNetworkHandler.Frequency?>(
            RedstoneLinkNetworkHandler.Frequency.of(signal.left),
            RedstoneLinkNetworkHandler.Frequency.of(signal.right)
        )
    }

    override fun getLocation(): BlockPos {
        return blockEntity.blockPos
    }
}
