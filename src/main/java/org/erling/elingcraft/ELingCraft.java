package org.erling.elingcraft;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;


import org.erling.elingcraft.data.res.DeferredResource;
import org.erling.elingcraft.oc2.block.VMBlockDeviceProvider;
import software.bernie.geckolib.GeckoLib;


// The value here should match an entry in the META-INF/mods.toml file
@Mod(ELingCraft.MODID)
public class ELingCraft {
    public static final String MODID = "elingcraft";


    public ELingCraft(FMLJavaModLoadingContext context){

          GeckoLib.initialize();
         DeferredResource.register(context.getModEventBus());


    }








}
