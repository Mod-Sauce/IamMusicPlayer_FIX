package dev.felnull.imp.maid

import com.github.tartaricacid.touhoulittlemaid.api.animation.ICustomAnimation
import com.github.tartaricacid.touhoulittlemaid.api.animation.IModelRenderer
import dev.felnull.imp.explatform.neoforge.IMPMaidExpectPlatformImpl
import dev.felnull.imp.item.BoomboxItem
import net.minecraft.util.Mth
import net.minecraft.world.entity.Mob
import java.util.HashMap

class HeadSwayAnimation : ICustomAnimation<Mob?> {
    override fun setRotationAngles(
        entity: Mob?,
        models: HashMap<String, out IModelRenderer>,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        val boombox = IMPMaidExpectPlatformImpl.getMaidBoombox(entity)
        if (boombox.isEmpty) return
        val data = BoomboxItem.getData(boombox, entity?.level()?.registryAccess())
        if (!data.isPlaying) return
        val head = ICustomAnimation.getPartOrNull(models, "head") ?: return
        val timeSeconds = ageInTicks / 10.0f
        val angle = -3.0f * Mth.sin(Mth.PI * timeSeconds)
        head.zRot = Math.toRadians(angle.toDouble()).toFloat()
    }
}