package dev.felnull.imp.create.displaySource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class BoomboxPlayModeSource : SingleLineDisplaySource() {
    override fun provideLine(
        displayLinkContext: DisplayLinkContext,
        displayTargetStats: DisplayTargetStats?
    ): MutableComponent? {
        val boomboxBlockEntity = displayLinkContext.sourceBlockEntity
        if (boomboxBlockEntity !is BoomboxBlockEntity) return EMPTY_LINE
        return boomboxBlockEntity.boomboxData.continuousType.component.copy()
    }

    override fun allowsLabeling(displayLinkContext: DisplayLinkContext?): Boolean {
        return true
    }

    override fun getName(): Component {
        return Component.translatable("imp.create.text.play_mode")
    }
}
