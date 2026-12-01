package dev.felnull.imp.explatform.neoforge

import dan200.computercraft.impl.Peripherals
import dan200.computercraft.shared.peripheral.generic.ComponentLookup
import dev.felnull.imp.integration.CCTIntegration
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

object IMPCCTExpectPlatformImpl {
    fun init() {
        Peripherals.addGenericLookup(ComponentLookup { var1: ServerLevel?, var2: BlockPos?, var3: BlockState?, blockEntity: BlockEntity?, var5: Direction? ->
            CCTIntegration.lookup(
                var1,
                var2,
                var3,
                blockEntity,
                var5
            )
        })
    }
}
