package dev.felnull.imp.create

import com.simibubi.create.api.behaviour.display.DisplaySource
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour
import com.simibubi.create.api.behaviour.movement.MovementBehaviour
import com.simibubi.create.foundation.data.CreateRegistrate
import com.tterrag.registrate.util.entry.BlockEntityEntry
import com.tterrag.registrate.util.entry.BlockEntry
import com.tterrag.registrate.util.entry.ItemEntry
import dev.architectury.networking.NetworkManager
import dev.architectury.platform.Platform
import dev.architectury.registry.menu.MenuRegistry
import dev.architectury.registry.registries.DeferredRegister
import dev.architectury.registry.registries.RegistrySupplier
import dev.felnull.imp.IamMusicPlayer
import dev.felnull.imp.block.IMPBlocks
import dev.felnull.imp.blockentity.IMPBlockEntities
import dev.felnull.imp.create.behaviour.BoomboxMovementBehaviour
import dev.felnull.imp.create.behaviour.BoomboxMovingInteractionBehaviour
import dev.felnull.imp.create.block.BoomboxControllerBlock
import dev.felnull.imp.create.block_entity.BoomboxControllerBlockEntity
import dev.felnull.imp.create.client.menu.BoomboxControllerMenu
import dev.felnull.imp.create.client.menu.MovingBoomboxMenu
import dev.felnull.imp.create.container.MovingBoomboxContainer
import dev.felnull.imp.create.displaySource.*
import dev.felnull.imp.create.network.*
import dev.felnull.imp.create.pointType.IMPPointTypes
import dev.felnull.imp.item.IMPCreativeModeTabs
import net.minecraft.ChatFormatting
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.block.Blocks
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.RegisterEvent
import org.modsauce.otyacraftenginerenewed.util.OEMenuUtil

object IMPCreate {
    @JvmField
    val REGISTRIES: CreateRegistrate = CreateRegistrate.create(IamMusicPlayer.MODID)

    private val MENUS: DeferredRegister<MenuType<*>> =
        DeferredRegister.create(IamMusicPlayer.MODID, Registries.MENU)

    @JvmField
    val MOVING_BOOMBOX_MENU: RegistrySupplier<MenuType<MovingBoomboxMenu>> =
        MENUS.register("moving_boombox_menu") {
            MenuRegistry.ofExtended { id, inventory, buf ->
                buf.readBoolean()
                val count = buf.readInt()
                val pos = buf.readBlockPos()
                val entityID = buf.readInt()
                MovingBoomboxMenu(
                    id,
                    inventory,
                    MovingBoomboxContainer.create(count, inventory.player.level(), pos, entityID),
                    pos,
                    ItemStack.EMPTY,
                    null,
                    entityID
                )
            }
        }

    @JvmField
    val BOOMBOX_CONTROLLER_MENU: RegistrySupplier<MenuType<BoomboxControllerMenu>> =
        MENUS.register("boombox_controller") {
            OEMenuUtil.createMenuType(::BoomboxControllerMenu)
        }

    @JvmField
    val BOOMBOX_CONTROLLER_BLOCK: BlockEntry<BoomboxControllerBlock> =
        REGISTRIES.block("boombox_controller") { props -> BoomboxControllerBlock(props) }
            .initialProperties { Blocks.IRON_BLOCK }
            .register()

    @JvmField
    val BOOMBOX_CONTROLLER_ITEM: ItemEntry<*> =
        REGISTRIES.item("boombox_controller") { props ->
            object : BlockItem(BOOMBOX_CONTROLLER_BLOCK.get(), props) {
                override fun appendHoverText(
                    stack: ItemStack,
                    context: TooltipContext,
                    tooltip: MutableList<Component>,
                    flag: TooltipFlag
                ) {
                    tooltip.add(
                        Component.translatable("block.iammusicplayer.boombox_controller.tip")
                            .withStyle(ChatFormatting.GRAY)
                    )
                }
            }
        }.register()

    @JvmField
    val BOOMBOX_CONTROLLER_BLOCK_ENTITY: BlockEntityEntry<BoomboxControllerBlockEntity> =
        REGISTRIES.blockEntity("boombox_controller", ::BoomboxControllerBlockEntity)
            .validBlock(BOOMBOX_CONTROLLER_BLOCK)
            .register()

    @JvmStatic
    fun init(bus: IEventBus) {
        // bring Net Music: Advanced Player to IAM 🤔
        MENUS.register()
        bus.addListener(::setup)

        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            ContraptionChangedPacketCTS.TYPE,
            ContraptionChangedPacketCTS.STREAM_CODEC,
            ContraptionChangedPacketCTS::handle
        )
        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            OpenBoomboxMenuPacket.TYPE,
            OpenBoomboxMenuPacket.STREAM_CODEC,
            OpenBoomboxMenuPacket::handle
        )
        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            MovingBoomboxInstructionMessage.TYPE,
            MovingBoomboxInstructionMessage.STREAM_CODEC,
            MovingBoomboxInstructionMessage::handle
        )
        NetworkManager.registerReceiver(
            NetworkManager.Side.S2C,
            MovingBoomboxInstructionReturnMessage.TYPE,
            MovingBoomboxInstructionReturnMessage.STREAM_CODEC,
            MovingBoomboxInstructionReturnMessage::handle
        )
        if (Platform.getEnv().isClient) {
            NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                ContraptionChangedPacketSTC.TYPE,
                ContraptionChangedPacketSTC.STREAM_CODEC,
                ContraptionChangedPacketSTC::handle
            )
        } else {
            NetworkManager.registerS2CPayloadType(
                ContraptionChangedPacketSTC.TYPE,
                ContraptionChangedPacketSTC.STREAM_CODEC
            )
        }

        bus.addListener(::onRegistry)
        bus.addListener(::onBuildCreativeTabs)

        registerBoomboxDisplaySource("boombox_lyric", ::BoomboxLyricSource)
        registerBoomboxDisplaySource("boombox_music_name", ::BoomboxMusicNameSource)
        registerBoomboxDisplaySource("boombox_play_list", ::BoomboxPlayListSource)
        registerBoomboxDisplaySource("boombox_play_mode", ::BoomboxPlayModeSource)
        registerBoomboxDisplaySource("boombox_play_percent", ::BoomboxPercentSource)

        REGISTRIES.registerEventListeners(bus)
    }

    // Replaces the five copy-pasted displaySource(...) blocks from the Java version
    private fun <T : DisplaySource> registerBoomboxDisplaySource(name: String, factory: () -> T) {
        REGISTRIES.displaySource(name) { factory() }
            .onRegisterAfter(Registries.BLOCK_ENTITY_TYPE) { source ->
                DisplaySource.BY_BLOCK_ENTITY.add(IMPBlockEntities.BOOMBOX.get(), source)
            }
            .register()
    }

    fun setup(event: FMLCommonSetupEvent) {
        event.enqueueWork {
            MovementBehaviour.REGISTRY.register(
                IMPBlocks.BOOMBOX.get(),
                BoomboxMovementBehaviour()
            )
            MovingInteractionBehaviour.REGISTRY.register(
                IMPBlocks.BOOMBOX.get(),
                BoomboxMovingInteractionBehaviour()
            )
        }
    }

    fun onBuildCreativeTabs(event: BuildCreativeModeTabContentsEvent) {
        if (event.tabKey == IMPCreativeModeTabs.MOD_TAB.key) {
            event.insertAfter(
                IMPBlocks.BOOMBOX.get().asItem().defaultInstance,
                BOOMBOX_CONTROLLER_BLOCK.asStack(),
                CreativeModeTab.TabVisibility.PARENT_TAB_ONLY
            )
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun onRegistry(event: RegisterEvent) {
        IMPPointTypes.init()
    }
}