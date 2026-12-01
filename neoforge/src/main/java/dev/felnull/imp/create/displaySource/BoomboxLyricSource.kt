package dev.felnull.imp.create.displaySource

import com.simibubi.create.api.behaviour.display.DisplaySource
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder
import com.simibubi.create.foundation.gui.widget.Label
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput
import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.music.resource.Lyric
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import java.util.List

class BoomboxLyricSource : DisplaySource() {
    override fun provideText(
        displayLinkContext: DisplayLinkContext,
        displayTargetStats: DisplayTargetStats?
    ): MutableList<MutableComponent?> {
        if (!IamMusicPlayer.getConfig().serverLyric) return List.of(
            Component.translatable("imp.create.text.lyric.disable")
        )

        val boomboxBlockEntity = displayLinkContext.sourceBlockEntity
        if (boomboxBlockEntity !is BoomboxBlockEntity) return EMPTY
        boomboxBlockEntity.updateLyric()
        val lyric: Lyric? = boomboxBlockEntity.lyric
        if (lyric == null) return EMPTY
        val part = lyric.getPart(boomboxBlockEntity.ringerPosition / 1000f)
        if (part.getA() == null) return EMPTY
        if (displayLinkContext.sourceConfig()
                .getInt("showTrans") == 0 && part.getB() != null
        ) return List.of<MutableComponent>(Component.literal(part.getA()), Component.literal(part.getB()))
        return List.of(Component.literal(part.getA()))
    }

    override fun initConfigurationWidgets(
        context: DisplayLinkContext?,
        builder: ModularGuiLineBuilder,
        isFirstLine: Boolean
    ) {
        super.initConfigurationWidgets(context, builder, isFirstLine)
        if (isFirstLine) return
        builder.addSelectionScrollInput(
            0, 137, { selectionScrollInput: SelectionScrollInput?, _: Label? ->
                selectionScrollInput!!.forOptions(
                    listOf<MutableComponent>(
                        Component.translatable("imp.create.text.showTrans.yes"),
                        Component.translatable("imp.create.text.showTrans.no")
                    )
                )
                    .titled(Component.translatable("imp.create.text.showTrans.title"))
            }, "showTrans"
        )
    }

    override fun getName(): Component {
        return Component.translatable("imp.create.text.lyric")
    }
}
