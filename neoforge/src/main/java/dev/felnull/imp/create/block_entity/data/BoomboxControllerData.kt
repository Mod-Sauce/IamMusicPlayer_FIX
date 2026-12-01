package dev.felnull.imp.create.block_entity.data

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.util.StringRepresentable
import net.minecraft.world.item.ItemStack
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.ArrayList
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier

@JvmRecord
data class BoomboxControllerData(val signals: MutableList<Signal?>?) {
    @JvmRecord
    data class Signal(val left: ItemStack, val right: ItemStack, val mode: Mode) {

        companion object {
            val CODEC: Codec<Signal> =
                RecordCodecBuilder.create { i ->
                    i.group(
                        ItemStack.OPTIONAL_CODEC
                            .fieldOf("left")
                            .forGetter(Signal::left),

                        ItemStack.OPTIONAL_CODEC
                            .fieldOf("right")
                            .forGetter(Signal::right),

                        StringRepresentable.fromEnum { Mode.entries.toTypedArray() }
                            .fieldOf("mode")
                            .forGetter(Signal::mode)
                    ).apply(i, ::Signal)
                }

            fun saveToNbt(tag: CompoundTag, data: Signal?, key: String) {
                if (data == null) return
                CODEC.encodeStart<Tag?>(NbtOps.INSTANCE, data)
                    .resultOrPartial { message: String? -> LOGGER.error(message) }
                    .ifPresent(Consumer { nbt: Tag? ->
                        if (nbt != null) {
                            tag.put(key, nbt)
                        }
                    })
            }

            fun loadFromNbt(tag: CompoundTag, key: String): Signal {
                if (!tag.contains(key)) return Signal(
                    ItemStack.EMPTY,
                    ItemStack.EMPTY,
                    Mode.NONE
                )
                val encoded = tag.get(key)!!
                val result: DataResult<Signal?> = CODEC.parse(
                    NbtOps.INSTANCE,
                    encoded
                )!!
                return result
                    .resultOrPartial { message: String? -> LOGGER.error(message) }
                    .orElse(
                        Signal(ItemStack.EMPTY, ItemStack.EMPTY, Mode.NONE)
                    )!!
            }
        }
    }

    enum class Mode(val input: Boolean) : StringRepresentable {
        NONE(false),
        PLAYING(false),
        PLAY(true),
        STOP(true),
        PAUSE(true),
        NEXT(true),
        SWITCH_PLAY_MODE(true);

        override fun getSerializedName(): String {
            return toString().lowercase()
        }

        val displayName: Component
            get() = Component.translatable(
                String.format(
                    "imp.text.boombox_controller.mode.%s",
                    serializedName
                )
            )
    }

    val editableSignals: MutableList<Signal?>
        get() = ArrayList(signals!!)

    companion object {
        val CODEC: Codec<BoomboxControllerData> =
            RecordCodecBuilder.create(Function { i: RecordCodecBuilder.Instance<BoomboxControllerData>? ->
                i!!
                    .group<MutableList<Signal?>?>(
                        Codec.list(Signal.CODEC)
                            .fieldOf("signals")
                            .forGetter(BoomboxControllerData::signals)
                    )
                    .apply(
                        i
                    ) { signals: MutableList<Signal?>? -> BoomboxControllerData(signals) }
            }
            )

        private val LOGGER: Logger = LogManager.getLogger(
            BoomboxControllerData::class.java
        )

        fun saveToNbt(
            tag: CompoundTag,
            data: BoomboxControllerData?,
            key: String
        ) {
            if (data == null) return
            CODEC.encodeStart<Tag?>(NbtOps.INSTANCE, data)
                .resultOrPartial { message: String? -> LOGGER.error(message) }
                .ifPresent(Consumer { nbt: Tag? ->
                    if (nbt != null) {
                        tag.put(key, nbt)
                    }
                })
        }

        fun loadFromNbt(
            tag: CompoundTag,
            key: String
        ): BoomboxControllerData {
            if (!tag.contains(key)) return BoomboxControllerData(mutableListOf())
            val encoded = tag.get(key)
            val result: DataResult<BoomboxControllerData> =
                CODEC.parse<Tag?>(NbtOps.INSTANCE, encoded)
            return result
                .resultOrPartial { message: String? -> LOGGER.error(message) }
                .orElse(BoomboxControllerData(mutableListOf()))!!
        }
    }
}
