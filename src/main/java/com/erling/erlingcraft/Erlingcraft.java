package com.erling.erlingcraft;

import com.erling.erlingcraft.ccapi.info.GetSubShipInfoFac;
import com.erling.erlingcraft.ccapi.examp.LuaApiFac;
import com.erling.erlingcraft.ccapi.scan.ScanEntityFac;
import com.erling.erlingcraft.ccapi.terrain.ScanTerrainFac;
//import com.erling.erlingcraft.cmd.test.TestShipCommands;
import com.erling.erlingcraft.peripheral.drivebywire.DriveByWirePeripheral;
import com.erling.erlingcraft.peripheral.motor.JointMotorPeripheral;
import com.erling.erlingcraft.peripheral.motor.RevoluteMotorPeripheral;
import com.erling.erlingcraft.peripheral.proxy.ProxyPeripheral;
import com.erling.erlingcraft.register.CreativeModeTabRegister;
import com.erling.erlingcraft.register.IRegisterFac;
import com.erling.erlingcraft.register.block.ProxyBlockRegister;
import com.erling.erlingcraft.register.item.LinkPeripheralItemRegister;
import com.mojang.logging.LogUtils;
import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import dev.simulated_team.simulated.compat.computercraft.peripherals.TorsionSpringPeripheral;
import dev.simulated_team.simulated.content.blocks.torsion_spring.TorsionSpringBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Erlingcraft.MODID)
public class Erlingcraft {

    public static final String MODID = "erlingcraft";

    public static final Logger LOGGER = LogUtils.getLogger();

    public Erlingcraft(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);

        IRegisterFac.BLOCKS.register(modEventBus);
        IRegisterFac.ITEMS.register(modEventBus);
        IRegisterFac.BLOCK_ENTITY_TYPES.register(modEventBus);
        IRegisterFac.CREATIVE_MODE_TABS.register(modEventBus);

        ProxyBlockRegister.register();
        LinkPeripheralItemRegister.register();
        CreativeModeTabRegister.register();


        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        ComputerCraftAPI.registerAPIFactory(new LuaApiFac());
        ComputerCraftAPI.registerAPIFactory(new GetSubShipInfoFac());
        ComputerCraftAPI.registerAPIFactory(new ScanEntityFac());
        ComputerCraftAPI.registerAPIFactory(new ScanTerrainFac());

        modEventBus.addListener((RegisterCapabilitiesEvent event) -> {

            ProxyPeripheral.register(event);
            DriveByWirePeripheral.register(event);
            JointMotorPeripheral.register(event);
            RevoluteMotorPeripheral.register(event);


            // Register Simulated (Create: Aeronautics) blocks as CC:Tweaked peripherals
            try {
                var torsionSpringType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(
                        ResourceLocation.fromNamespaceAndPath("simulated", "torsion_spring")
                );
                if (torsionSpringType != null) {
                    event.registerBlockEntity(
                            PeripheralCapability.get(),
                            torsionSpringType,
                            (blockEntity, side) ->
                                    new TorsionSpringPeripheral((TorsionSpringBlockEntity) blockEntity)
                    );
                    LOGGER.info("Simulated torsion spring peripheral registered");
                }
            } catch (Exception e) {
                LOGGER.warn("Simulated mod not available, skipping peripheral registration: {}", e.getMessage());
            }
        });
    }

    private void commonSetup(final FMLCommonSetupEvent event) {

        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.logDirtBlock) LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));

        LOGGER.info(Config.magicNumberIntroduction + Config.magicNumber);

        Config.items.forEach((item) -> LOGGER.info("ITEM >> {}", item.toString()));
    }




    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

        LOGGER.info("HELLO from server starting");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
//        TestShipCommands.onRegisterCommands(event);
    }


}
