package dev.felnull.imp.create.displaySource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import net.minecraft.network.chat.Component

class BoomboxPercentSource : PercentOrProgressBarDisplaySource() {
    override fun getProgress(displayLinkContext: DisplayLinkContext): Float? {
        val boomboxBlockEntity = displayLinkContext.sourceBlockEntity
        if (boomboxBlockEntity !is BoomboxBlockEntity ||
            boomboxBlockEntity.getRingerMusicSource() == null
        ) return null
        return boomboxBlockEntity.ringerPosition / (boomboxBlockEntity.getRingerMusicSource()?.duration
            ?.toFloat() ?: return null)
    }

    override fun progressBarActive(displayLinkContext: DisplayLinkContext?): Boolean {
        return true
    }

    override fun allowsLabeling(displayLinkContext: DisplayLinkContext?): Boolean {
        return true
    }

    override fun getName(): Component {
        return Component.translatable("imp.create.text.music_percent")
    }
}
