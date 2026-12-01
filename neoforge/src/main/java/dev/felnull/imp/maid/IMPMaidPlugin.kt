package dev.felnull.imp.maid

import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid
import com.github.tartaricacid.touhoulittlemaid.api.LittleMaidExtension
import com.github.tartaricacid.touhoulittlemaid.client.animation.HardcodedAnimationManger

@LittleMaidExtension
class IMPMaidPlugin : ILittleMaid {
    override fun addHardcodeAnimation(manger: HardcodedAnimationManger) {
        manger.addMaidAnimation(HeadSwayAnimation())
    }
}
