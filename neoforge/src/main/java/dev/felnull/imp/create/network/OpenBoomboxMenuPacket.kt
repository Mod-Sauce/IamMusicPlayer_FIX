package dev.felnull.imp.create.network

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.architectury.networking.NetworkManager
import dev.architectury.registry.menu.ExtendedMenuProvider
import dev.architectury.registry.menu.MenuRegistry
import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.block.IMPBaseEntityBlock
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.behaviour.BoomboxMovementBehaviour
import dev.felnull.imp.create.client.menu.MovingBoomboxMenu
import dev.felnull.imp.create.container.MovingBoomboxContainer
import dev.felnull.imp.item.BoomboxItem
import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import java.util.function.BiFunction


@JvmRecord
data class OpenBoomboxMenuPacket(
    val entityID: Int,
    val pos: BlockPos?
) : CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload?> {
        return TYPE
    }

    companion object {
        val TYPE: CustomPacketPayload.Type<OpenBoomboxMenuPacket?> = CustomPacketPayload.Type<OpenBoomboxMenuPacket?>(
            ResourceLocation.fromNamespaceAndPath(
                IamMusicPlayer.MODID, "open_boombox_menu"
            )
        )
        val STREAM_CODEC: StreamCodec<ByteBuf?, OpenBoomboxMenuPacket?> =
            StreamCodec.composite<ByteBuf?, OpenBoomboxMenuPacket?, Int?, BlockPos?>(
                ByteBufCodecs.INT,
                OpenBoomboxMenuPacket::entityID,
                BlockPos.STREAM_CODEC,
                OpenBoomboxMenuPacket::pos
            ) { entityID: Int?, pos: BlockPos? -> OpenBoomboxMenuPacket(entityID!!, pos) }

        fun handle(packet: OpenBoomboxMenuPacket, packetContext: NetworkManager.PacketContext) {
            val entity = packetContext.player.level().getEntity(packet.entityID)
            if (entity !is AbstractContraptionEntity) return
            val contraption = entity.getContraption()
            val a = contraption.getActorAt(packet.pos) ?: return
            val content = a.getRight()
            val be: BoomboxBlockEntity = object : BoomboxBlockEntity(content.localPos, content.state) {
                override fun stillValid(player: Player): Boolean {
                    return isUsableByPlayer(player)
                }

                override fun isUsableByPlayer(player: Player): Boolean {
                    val actor = contraption.getActorAt(packet.pos) ?: return false
                    return entity.isAlive && player.distanceToSqr(
                        actor.right.position
                    ) <= 64.0
                }

                 override fun setChanged() {
                    BoomboxMovementBehaviour.saveData(
                        content, blockState.setValue(IMPBaseEntityBlock.POWERED, isPowered),
                        saveWithoutMetadata(content.world.registryAccess())
                    )
                }

                override fun updateLyric() {
                }
            }
            be.loadCustomOnly(content.blockEntityData, content.world.registryAccess())
            MenuRegistry.openExtendedMenu(packetContext.player as ServerPlayer?, object : ExtendedMenuProvider {
                override fun saveExtraData(buf: FriendlyByteBuf) {
                    buf.writeBoolean(false)
                    buf.writeInt(be.containerSize)
                    buf.writeBlockPos(content.localPos)
                    buf.writeInt(entity.id)
                }

                override fun getDisplayName(): Component {
                    return be.displayName
                }

                override fun createMenu(i: Int, arg: Inventory, arg2: Player): AbstractContainerMenu {
                    return MovingBoomboxMenu(
                        i, arg, MovingBoomboxContainer(
                            be.containerSize,
                            entity, content.localPos
                        ),
                        content.localPos, ItemStack.EMPTY, null, entity.getId()
                    )
                }
            })
        }
    }
}
