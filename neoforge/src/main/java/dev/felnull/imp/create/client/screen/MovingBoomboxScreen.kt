package dev.felnull.imp.create.client.screen

import com.simibubi.create.content.contraptions.AbstractContraptionEntity
import dev.architectury.networking.NetworkManager
import dev.felnull.imp.blockentity.BoomboxBlockEntity
import dev.felnull.imp.client.gui.screen.BoomboxScreen
import dev.felnull.imp.create.behaviour.BoomboxMovementBehaviour
import dev.felnull.imp.create.client.menu.MovingBoomboxMenu
import dev.felnull.imp.create.network.MovingBoomboxInstructionMessage
import dev.felnull.imp.inventory.BoomboxMenu
import net.minecraft.client.Minecraft
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.level.block.entity.BlockEntity

class MovingBoomboxScreen(abstractContainerMenu: BoomboxMenu?, inventory: Inventory?, component: Component?) :
    BoomboxScreen(abstractContainerMenu, inventory, component) {
    override fun getBlockEntity(): BlockEntity? {
        val level = Minecraft.getInstance().level ?: return null
        val entity = level.getEntity((menu as MovingBoomboxMenu).entityID)
        if (entity !is AbstractContraptionEntity) return null
        val actor = entity.getContraption().getActorAt(blockPos) ?: return null
        val content = actor.getRight()
        val be: BoomboxBlockEntity = object : BoomboxBlockEntity(blockPos, content.state) {
            override fun setChanged() {
                BoomboxMovementBehaviour.saveData(
                    content, blockState,
                    saveWithoutMetadata(content.world.registryAccess())
                )
            }

            override fun updateLyric() {
            }
        }
        be.loadCustomOnly(content.blockEntityData, level.registryAccess())
        return be
    }

    override fun instruction(name: String, data: CompoundTag) {
        NetworkManager.sendToServer<MovingBoomboxInstructionMessage?>(
            MovingBoomboxInstructionMessage(
                instructionID, blockPos, (menu as MovingBoomboxMenu).entityID, name, data
            )
        )
    }
}
