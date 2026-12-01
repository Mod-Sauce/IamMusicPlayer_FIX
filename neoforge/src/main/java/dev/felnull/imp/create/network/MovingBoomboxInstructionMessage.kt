package dev.felnull.imp.create.network

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.architectury.networking.NetworkManager
import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.block.BoomboxData
import dev.felnull.imp.block.BoomboxData.DataAccess
import dev.felnull.imp.block.IMPBaseEntityBlock
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.behaviour.BoomboxMovementBehaviour
import dev.felnull.imp.server.music.ringer.IMusicRinger
import dev.felnull.imp.server.music.ringer.MusicRingManager
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.UUID

@JvmRecord
data class MovingBoomboxInstructionMessage(
    val instructionScreenID: UUID,
    val localPos: BlockPos,
    val entityID: Int,
    val name: String,
    val data: CompoundTag
) : CustomPacketPayload {

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> {
        return TYPE
    }

    fun handle(packetContext: NetworkManager.PacketContext) {
        val entity = packetContext.player.level().getEntity(this.entityID)
        if (entity !is AbstractContraptionEntity) return
        val contraption = entity.contraption
        val a = contraption.getActorAt(localPos) ?: return
        val content = a.right

        val be: BoomboxBlockEntity = object : BoomboxBlockEntity(localPos, content.state) {
            override fun setPower(on: Boolean) {
                if (on != isPowered) {
                    BoomboxMovementBehaviour.saveData(
                        content,
                        blockState.setValue(IMPBaseEntityBlock.POWERED, on)
                    )
                }
            }

            override fun setChanged() {
                BoomboxMovementBehaviour.saveData(
                    content,
                    blockState.setValue(IMPBaseEntityBlock.POWERED, isPowered),
                    saveWithoutMetadata(content.world.registryAccess())
                )
            }

            override fun updateLyric() {
            }
        }

        be.setBoomboxDataReally(BoomboxData(null, object : DataAccess {
            override fun getCassetteTape(): ItemStack? {
                return be.cassetteTape
            }

            override fun getAntenna(): ItemStack? {
                return be.antenna
            }

            override fun isPowered(): Boolean {
                return be.isPowered
            }

            override fun setPower(power: Boolean) {
                be.setPower(power)
            }

            override fun getRinger(): IMusicRinger? {
                if (content.blockEntityData.contains("RingerUUID") &&
                    MusicRingManager.getInstance().hasRinger(content.blockEntityData.getUUID("RingerUUID"))
                ) {
                    return MusicRingManager.getInstance().getRinger(content.blockEntityData.getUUID("RingerUUID"))
                }
                return be
            }

            override fun getPosition(): Vec3? {
                return be.spatialPosition
            }

            override fun setCassetteTape(stack: ItemStack?) {
                be.setItemNoUpdate(0, stack)
            }

            override fun dataUpdate(data: BoomboxData?) {
                be.setChanged()
            }
        }))
        be.loadCustomOnly(content.blockEntityData, entity.level().registryAccess())

        val player = packetContext.player as ServerPlayer
        NetworkManager.sendToPlayer(
            player,
            MovingBoomboxInstructionReturnMessage(
                instructionScreenID, localPos, entityID, name,
                be.onInstruction(player, name, data)
            )
        )
    }

    companion object {
        @JvmField
        val TYPE: CustomPacketPayload.Type<MovingBoomboxInstructionMessage> =
            CustomPacketPayload.Type(
                ResourceLocation.fromNamespaceAndPath(
                    IamMusicPlayer.MODID,
                    "moving_block_entity_instruction"
                )
            )

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, MovingBoomboxInstructionMessage> =
            StreamCodec.of(
                { buf, msg -> encode(buf, msg) },
                { buf -> decode(buf) }
            )

        @JvmStatic
        fun encode(buf: RegistryFriendlyByteBuf, msg: MovingBoomboxInstructionMessage) {
            buf.writeUUID(msg.instructionScreenID)
            buf.writeBlockPos(msg.localPos)
            buf.writeInt(msg.entityID)
            buf.writeUtf(msg.name)
            buf.writeNbt(msg.data)
        }

        @JvmStatic
        fun decode(buf: RegistryFriendlyByteBuf): MovingBoomboxInstructionMessage {
            return MovingBoomboxInstructionMessage(
                buf.readUUID(),
                buf.readBlockPos(),
                buf.readInt(),
                buf.readUtf(),
                buf.readNbt()!!
            )
        }
    }
}