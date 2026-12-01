package dev.felnull.imp.explatform.neoforge

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.felnull.imp.block.BoomboxData
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player

object IMPCreateHUDExpectPlatformImpl {
    fun getDataFromPlayer(player: Player): BoomboxData? {
        val c = player.vehicle
        if (c !is AbstractContraptionEntity) return null
        for (pair in c.getContraption().getActors()) {
            if (pair.right.state.`is`(IMPBlocks.BOOMBOX.get())) {
                val be = BoomboxBlockEntity(BlockPos.ZERO, pair.right.state)
                be.loadCustomOnly(pair.right.blockEntityData, player.level().registryAccess())
                return be.boomboxData
            }
        }
        return null
    }
}
