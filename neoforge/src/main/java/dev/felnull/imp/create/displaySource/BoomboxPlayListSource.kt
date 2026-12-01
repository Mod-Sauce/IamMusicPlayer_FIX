package dev.felnull.imp.create.displaySource

import com.simibubi.create.api.behaviour.display.DisplaySource
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder
import com.simibubi.create.foundation.gui.widget.Label
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput
import com.simibubi.create.foundation.gui.widget.TooltipArea
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.music.resource.Music
import dev.felnull.imp.server.music.MusicManager
import dev.felnull.imp.server.saveddata.MusicSaveData
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class BoomboxPlayListSource : DisplaySource() {
    override fun provideText(
        displayLinkContext: DisplayLinkContext,
        displayTargetStats: DisplayTargetStats?
    ): MutableList<MutableComponent?> {
        val boomboxBlockEntity = displayLinkContext.sourceBlockEntity
        if (boomboxBlockEntity !is BoomboxBlockEntity) return EMPTY
        val select: Music = boomboxBlockEntity.boomboxData.selectedMusic ?: return EMPTY
        val mode = displayLinkContext.sourceConfig().getInt("add_number")
        val count: Int = try {
            displayLinkContext.sourceConfig().getString("max_count").toInt()
        } catch (_: NumberFormatException) {
            1
        }
        val maxCount = Math.clamp(count.toLong(), 1, Int.MAX_VALUE)

        val playList = MusicManager.getInstance()
            .getPlaylistByMusic(boomboxBlockEntity.serverLevel.server, select.uuid)
        val musics = MusicSaveData.get(boomboxBlockEntity.serverLevel.server).musics
        if (playList == null) return EMPTY
        val start = playList.musicList.indexOf(select.uuid)
        if (start < 0) return EMPTY
        val texts = ArrayList<MutableComponent?>()
        for (i in 0..<maxCount) {
            val index = start + i
            if (index >= playList.musicList.size) break
            val text = Component.empty()
            if (mode == 0) text.append(String.format("%d.", i + 1))
            val music = musics[playList.musicList[index]] ?: break
            text.append(Component.literal(music.name))
            texts.add(text)
        }

        return texts
    }

    override fun initConfigurationWidgets(
        context: DisplayLinkContext?,
        builder: ModularGuiLineBuilder,
        isFirstLine: Boolean
    ) {
        super.initConfigurationWidgets(context, builder, isFirstLine)
        if (isFirstLine) return
        builder.addSelectionScrollInput(
            0, 68, { selectionScrollInput: SelectionScrollInput?, _: Label? ->
                selectionScrollInput!!.forOptions(
                    listOf<MutableComponent>(
                        Component.translatable("imp.create.text.add_number.yes"),
                        Component.translatable("imp.create.text.add_number.no")
                    )
                )
                    .titled(Component.translatable("imp.create.text.add_number.title"))
            }, "add_number"
        )
        builder.addIntegerTextInput(69, 68, { _: EditBox?, _: TooltipArea? -> }, "max_count")
    }

    override fun getName(): Component {
        return Component.translatable("imp.create.text.play_list")
    }
}
