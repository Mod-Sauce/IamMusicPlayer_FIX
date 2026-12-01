package dev.felnull.imp.create.displaySource

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.music.resource.Music
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class BoomboxMusicNameSource : SingleLineDisplaySource() {
    override fun provideLine(
        displayLinkContext: DisplayLinkContext,
        displayTargetStats: DisplayTargetStats?
    ): MutableComponent {

        val boomboxBlockEntity = displayLinkContext.sourceBlockEntity
        if (boomboxBlockEntity !is BoomboxBlockEntity) return EMPTY_LINE

        val music = if (boomboxBlockEntity.boomboxData.isRadioRemote) boomboxBlockEntity.boomboxData.selectedMusic
        else boomboxBlockEntity.boomboxData.getCassetteTapeMusic()
        if (music == null) return EMPTY_LINE
        return Component.literal(music.name)
    }

    override fun allowsLabeling(displayLinkContext: DisplayLinkContext?): Boolean {
        return true
    }

    override fun getName(): Component {
        return Component.translatable("imp.create.text.music_name")
    }
}
