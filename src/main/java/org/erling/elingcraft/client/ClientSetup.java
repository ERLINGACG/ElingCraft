package org.erling.elingcraft.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.erling.elingcraft.ELingCraft;

import org.erling.elingcraft.gmissile.GMissileRenderer;
import org.erling.elingcraft.gmissile.ModEntities;
import org.erling.elingcraft.gmissile.block.GMissileBlockEntities;
import org.erling.elingcraft.gmissile.block.GMissileBlockRenderer;

@Mod.EventBusSubscriber(modid = ELingCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // 这里可以留空，渲染器注册在下面的方法中
    }

    @SubscribeEvent
    public static void registerRenderers_1(EntityRenderersEvent.RegisterRenderers event) {
        // 正确注册渲染器
        event.registerEntityRenderer(ModEntities.GMISSILE.get(), GMissileRenderer::new);
        event.registerBlockEntityRenderer(GMissileBlockEntities.G_MISSILE_BLOCK_ENTITY.get(),
                GMissileBlockRenderer::new);
    }

}
