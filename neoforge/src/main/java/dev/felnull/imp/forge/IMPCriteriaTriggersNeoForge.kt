package dev.felnull.imp.forge

import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.advancements.IMPCriteriaTriggers
import net.minecraft.advancements.CriterionTrigger
import net.minecraft.advancements.critereon.SimpleCriterionTrigger
import net.minecraft.core.registries.Registries
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object IMPCriteriaTriggersNeoForge {
    val TRIGGERS: DeferredRegister<CriterionTrigger<*>?> =
        DeferredRegister.create<CriterionTrigger<*>?>(Registries.TRIGGER_TYPE, IamMusicPlayer.MODID)
    val ADD_MUSIC_TRIGGER: Supplier<SimpleCriterionTrigger<*>?> =
        registry("add_music", Supplier { IMPCriteriaTriggers.ADD_MUSIC })
    val WRITE_CASSETTE_TAPE_TRIGGER: Supplier<SimpleCriterionTrigger<*>?> =
        registry("write_cassette_type", Supplier { IMPCriteriaTriggers.WRITE_CASSETTE_TAPE })
    val LISTEN_TO_MUSIC_TRIGGER: Supplier<SimpleCriterionTrigger<*>?> =
        registry("listen_to_music", Supplier { IMPCriteriaTriggers.LISTEN_TO_MUSIC })

    fun registry(id: String, supplier: Supplier<SimpleCriterionTrigger<*>?>): Supplier<SimpleCriterionTrigger<*>?> {
        return TRIGGERS.register<SimpleCriterionTrigger<*>?>(id, supplier)
    }

    fun registry(bus: IEventBus) {
        TRIGGERS.register(bus)
    }
}
