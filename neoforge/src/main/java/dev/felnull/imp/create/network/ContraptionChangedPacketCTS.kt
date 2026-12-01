// Thanks Kaleidoscope Contraption
package dev.felnull.imp.create.network

import com.mojang.datafixers.util.Function4
import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.architectury.networking.NetworkManager
import dev.felnull.imp.IamMusicPlayer
import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

@JvmRecord
data class ContraptionChangedPacketCTS(
    val entityID: Int,
    val pos: BlockPos,
    val state: BlockState,
    val data: CompoundTag
) : CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload?> {
        return TYPE
    }

    companion object {
        val TYPE: CustomPacketPayload.Type<ContraptionChangedPacketCTS?> =
            CustomPacketPayload.Type<ContraptionChangedPacketCTS?>(
                ResourceLocation.fromNamespaceAndPath(
                    IamMusicPlayer.MODID, "contraption_changed_cts"
                )
            )
        val STREAM_CODEC: StreamCodec<ByteBuf?, ContraptionChangedPacketCTS?> =
            StreamCodec.composite<ByteBuf?, ContraptionChangedPacketCTS?, Int, BlockPos?, BlockState?, CompoundTag>(
                ByteBufCodecs.INT,
                ContraptionChangedPacketCTS::entityID,
                BlockPos.STREAM_CODEC,
                ContraptionChangedPacketCTS::pos,
                ByteBufCodecs.fromCodec<BlockState?>(BlockState.CODEC),
                ContraptionChangedPacketCTS::state,
                ByteBufCodecs.COMPOUND_TAG,
                ContraptionChangedPacketCTS::data,
                Function4 { entityID: Int, pos: BlockPos, state: BlockState, data: CompoundTag ->
                    ContraptionChangedPacketCTS(
                        entityID,
                        pos,
                        state,
                        data
                    )
                }
            )

        fun handle(packet: ContraptionChangedPacketCTS, packetContext: NetworkManager.PacketContext) {
            val entity = packetContext.player.level().getEntity(packet.entityID)
            if (entity !is AbstractContraptionEntity) return
            val contraption = entity.getContraption()
            val a = contraption.getActorAt(packet.pos) ?: return
            a.right!!.blockEntityData = packet.data
            val r: StructureTemplate.StructureBlockInfo = contraption.getBlocks().remove(packet.pos)!!
            contraption.getBlocks()[packet.pos] = StructureTemplate.StructureBlockInfo(r.pos(), packet.state, packet.data)
        }
    }
}
