package org.erling.elingcraft.item.ifuze;

import net.minecraft.world.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.ITEMS;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CustomFuzeItem  {
    public static final RegistryObject<Item> CUSTOM_TIMED_FUZE = ITEMS.register(
            "custom_timed_fuze", // 物品ID
            () -> new CustomTimedFuze(new Item.Properties()) // 物品属性
    );
}
