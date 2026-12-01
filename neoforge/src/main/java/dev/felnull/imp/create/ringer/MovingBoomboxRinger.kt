package dev.felnull.imp.create.ringer

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import com.simibubi.create.content.contraptions.behaviour.MovementContext
import dev.felnull.imp.block.BoomboxData
import dev.felnull.imp.block.IMPBaseEntityBlock
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.create.behaviour.BoomboxMovementBehaviour
import dev.felnull.imp.music.tracker.IMPMusicTrackers
import dev.felnull.imp.music.tracker.MusicTrackerEntry
import dev.felnull.imp.server.music.ringer.IBoomboxRinger
import dev.felnull.imp.server.saveddata.EarphoneSaveData
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3
import java.util.*

class MovingBoomboxRinger(private val localPos: BlockPos?, private val entity: AbstractContraptionEntity) :
    IBoomboxRinger {
    private var ringerUUID: UUID? = UUID.randomUUID()

    fun setRingerUUID(ringerUUID: UUID?) {
        this.ringerUUID = ringerUUID
    }

    override fun getRingerBoomboxData(): BoomboxData {
        return getBoomboxData(localPos, entity)!!
    }

    override fun getRingerName(): Component {
        return Component.translatable("imp.ringer.have", IMPBlocks.BOOMBOX.get().name, entity.name)
    }

    override fun getRingerLevel(): ServerLevel {
        return entity.level() as ServerLevel
    }

    override fun getRingerUUID(): UUID? {
        return ringerUUID
    }

    override fun exists(): Boolean {
        return entity.isAlive && ringerBoomboxData.isPlaying
    }

    override fun getRingerTracker(): MusicTrackerEntry {
        if (ringerBoomboxData.earphoneUUID != null) {
            val loc = EarphoneSaveData.getInstance(serverLevel).get(ringerBoomboxData.earphoneUUID)
            if (loc != null) {
                val entity = serverLevel.getEntity(loc.ownerUUID)
                if (entity != null) return IMPMusicTrackers.createEntityTracker(
                    entity,
                    getRingerVolume(),
                    getRingerRange()
                )
            }
        }
        return IMPMusicTrackers.createFixedTracker(getRingerSpatialPosition(), getRingerVolume(), getRingerRange())
    }

    override fun getRingerSpatialPosition(): Vec3 {
        if (ringerBoomboxData.earphoneUUID != null) {
            val loc = EarphoneSaveData.getInstance(serverLevel).get(ringerBoomboxData.earphoneUUID)
            if (loc != null) {
                val entity = serverLevel.getEntity(loc.ownerUUID)
                if (entity != null) return entity.position()
            }
        }
        return getContext(localPos, entity)!!.position
    }

    companion object {
        fun load(
            localPos: BlockPos?,
            contraptionEntity: AbstractContraptionEntity,
            tag: CompoundTag
        ): MovingBoomboxRinger {
            val instance = MovingBoomboxRinger(localPos, contraptionEntity)
            if (tag.contains("RingerUUID")) instance.setRingerUUID(tag.getUUID("RingerUUID"))
            return instance
        }

        fun getBoomboxData(localPos: BlockPos?, contraptionEntity: AbstractContraptionEntity): BoomboxData? {
            val be: BoomboxBlockEntity = getBoomboxEntity(localPos, contraptionEntity) ?: return null
            return be.boomboxData
        }

        fun getBoomboxEntity(localPos: BlockPos?, contraptionEntity: AbstractContraptionEntity): BoomboxBlockEntity? {
            val context: MovementContext = getContext(localPos, contraptionEntity) ?: return null

            val be: BoomboxBlockEntity = object : BoomboxBlockEntity(localPos, context.state) {
                override fun setChanged() {
                    BoomboxMovementBehaviour.saveData(
                        context,
                        blockState.setValue(IMPBaseEntityBlock.POWERED, isPowered),
                        saveWithoutMetadata(context.world.registryAccess())
                    )
                }
                override fun updateLyric() {
                }
            }
            be.loadCustomOnly(context.blockEntityData, context.world.registryAccess())
            return be
        }

        fun getContext(localPos: BlockPos?, contraptionEntity: AbstractContraptionEntity): MovementContext? {
            val actor = contraptionEntity.getContraption().getActorAt(localPos) ?: return null
            return actor.right
        }
    }
}
