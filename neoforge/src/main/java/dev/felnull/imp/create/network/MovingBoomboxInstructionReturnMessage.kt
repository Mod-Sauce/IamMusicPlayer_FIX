package dev.felnull.imp.create.network

import dev.architectury.networking.NetworkManager
import dev.felnull.imp.IamMusicPlayer
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.codec.StreamDecoder
import net.minecraft.network.codec.StreamEncoder
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import org.modsauce.otyacraftenginerenewed.client.gui.screen.InstructionBEScreen
import java.util.*

@JvmRecord
data class MovingBoomboxInstructionReturnMessage(
    val instructionScreenID: UUID,
    val localPos: BlockPos,
    val entityID: Int,
    val name: String,
    val data: CompoundTag
) : CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload?> {
        return TYPE
    }

    fun handle(packetContext: NetworkManager.PacketContext?) {
        val mc = Minecraft.getInstance()
        val screen = mc.screen
        if (screen is InstructionBEScreen && screen.instructionID == this.instructionScreenID) screen.onInstructionReturn(
            this.name,
            this.data
        )
    }

    companion object {
        val TYPE: CustomPacketPayload.Type<MovingBoomboxInstructionReturnMessage?> =
            CustomPacketPayload.Type<MovingBoomboxInstructionReturnMessage?>(
                ResourceLocation.fromNamespaceAndPath(
                    IamMusicPlayer.MODID,
                    "moving_block_entity_instruction_return"
                )
            )

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf?, MovingBoomboxInstructionReturnMessage?> =
            StreamCodec.of<RegistryFriendlyByteBuf?, MovingBoomboxInstructionReturnMessage?>(
                { buf: RegistryFriendlyByteBuf?, msg: MovingBoomboxInstructionReturnMessage? ->
                    Companion.encode(
                        buf!!,
                        msg!!
                    )
                },
                { buf: RegistryFriendlyByteBuf? -> Companion.decode(buf!!) }
            )

        fun encode(buf: RegistryFriendlyByteBuf, msg: MovingBoomboxInstructionReturnMessage) {
            buf.writeUUID(msg.instructionScreenID)
            buf.writeBlockPos(msg.localPos)
            buf.writeInt(msg.entityID)
            buf.writeUtf(msg.name)
            buf.writeNbt(msg.data)
        }

        fun decode(buf: RegistryFriendlyByteBuf): MovingBoomboxInstructionReturnMessage {
            return MovingBoomboxInstructionReturnMessage(
                buf.readUUID(),
                buf.readBlockPos(),
                buf.readInt(),
                buf.readUtf(),
                buf.readNbt()!!
            )
        }
    }
}