package dev.felnull.imp.create.behaviour

import com.simibubi.create.api.behaviour.movement.MovementBehaviour
import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import com.simibubi.create.content.contraptions.behaviour.MovementContext
import dev.architectury.networking.NetworkManager
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.network.ContraptionChangedPacketSTC
import dev.felnull.imp.create.ringer.MovingBoomboxRinger
import dev.felnull.imp.forge.mixin.UpdateTagsAccessor
import dev.felnull.imp.server.music.ringer.MusicRingManager
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

class BoomboxMovementBehaviour : MovementBehaviour {
    override fun tick(context: MovementContext) {
        if (!context.world.isClientSide) {
            val be: BoomboxBlockEntity = object : BoomboxBlockEntity(BlockPos.ZERO, context.state) {
                override fun updateLyric() {
                }
            }
            be.loadCustomOnly(context.blockEntityData, context.world.registryAccess())
            val tag = context.blockEntityData
            val uuid = if (tag.contains("RingerUUID")) tag.getUUID("RingerUUID") else null
            val ringers = MusicRingManager.getInstance().getMusicRing(context.world as ServerLevel?)
            val instance: MovingBoomboxRinger = if (uuid != null && ringers.hasRinger(uuid)) {
                ringers.ringers[uuid] as MovingBoomboxRinger
            } else {
                MovingBoomboxRinger.load(context.localPos, context.contraption.entity, context.blockEntityData)
            }
            be.boomboxData.tick(context.world)
            instance.ringerTick()
            val data = be.saveWithoutMetadata(context.world.registryAccess())
            data.putUUID("RingerUUID", instance.ringerUUID!!)
            saveData(context, data)
        }
    }

    companion object {
        fun saveData(context: MovementContext, data: CompoundTag) {
            saveData(context, context.state, data)
        }

        fun saveData(content: MovementContext, blockState: BlockState) {
            saveData(content, blockState, content.blockEntityData)
        }

        fun saveData(context: MovementContext, state: BlockState, data: CompoundTag) {
            val localPos = context.localPos
            val entity = context.contraption.entity
            if (entity !is AbstractContraptionEntity) return
            val contraption = entity.getContraption()
            val actor = contraption.getActorAt(localPos) ?: return
            val ctx = actor.right ?: return

            if (context.blockEntityData.contains("RingerUUID") && !data.contains("RingerUUID")) data.putUUID(
                "RingerUUID",
                context.blockEntityData.getUUID("RingerUUID")
            )

            ctx.blockEntityData = data
            ctx.state = state
            val old: StructureTemplate.StructureBlockInfo = contraption.getBlocks().remove(localPos)!!
            contraption.getBlocks()[localPos] = StructureTemplate.StructureBlockInfo(old.pos(), state, data)

            val updateTags = (context.contraption as UpdateTagsAccessor).getUpdateTags()
            updateTags[context.localPos] = context.blockEntityData
            if (context.world is ServerLevel) NetworkManager.sendToPlayers<ContraptionChangedPacketSTC?>(
                context.world.players().filterIsInstance<ServerPlayer>(),
                ContraptionChangedPacketSTC(entity.id, localPos, state, data)
            )
        }
    }
}
