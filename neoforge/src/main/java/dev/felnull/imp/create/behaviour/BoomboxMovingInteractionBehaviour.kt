package dev.felnull.imp.create.behaviour

import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour
import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.architectury.networking.NetworkManager
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.create.network.OpenBoomboxMenuPacket
import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player

class BoomboxMovingInteractionBehaviour : MovingInteractionBehaviour() {
    override fun handlePlayerInteraction(
        player: Player,
        activeHand: InteractionHand?,
        localPos: BlockPos?,
        contraptionEntity: AbstractContraptionEntity
    ): Boolean {
        val actorAt = contraptionEntity.getContraption().getActorAt(localPos) ?: return false
        val content = actorAt.getRight()
        if (player.level().isClientSide && content.state.`is`(IMPBlocks.BOOMBOX.get())) {
            NetworkManager.sendToServer<OpenBoomboxMenuPacket?>(
                OpenBoomboxMenuPacket(
                    contraptionEntity.id,
                    localPos
                )
            )
            return true
        }
        return false
    }
}
