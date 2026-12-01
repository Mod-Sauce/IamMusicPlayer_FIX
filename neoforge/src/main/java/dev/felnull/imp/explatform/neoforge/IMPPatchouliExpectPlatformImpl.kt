package dev.felnull.imp.explatform.neoforge

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import vazkii.patchouli.api.PatchouliAPI


object IMPPatchouliExpectPlatformImpl {
    fun openBookGUI(player: ServerPlayer?, location: ResourceLocation?) {
        PatchouliAPI.get().openBookGUI(player, location)
    }
}
