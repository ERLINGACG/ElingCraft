package org.erling.elingcraft.tab;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import org.erling.elingcraft.gmissile.block.GMissileBlock;

import org.erling.elingcraft.item.ifuze.CustomFuzeItem;

import static org.erling.elingcraft.ELingCraft.MODID;
//import static org.erling.elingcraft.item.arm.TestGlass.EXAMPLE_ITEM;
import static org.erling.elingcraft.item.arm.TestGlass.GLASS_HELMET;
import static org.erling.elingcraft.data.res.DeferredResource.CREATIVE_MODE_TABS;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ElingCraftTab {


    // 添加一个tab，title标题，icon显示图标，displayItem是指tab中添加的内容，这里传入一个lammabd表达式，通过poutput添加物品，这里添加了我们的ruby
    public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register(
            "example_tab", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> GLASS_HELMET.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(GLASS_HELMET.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(CustomFuzeItem.CUSTOM_TIMED_FUZE.get());
                 output.accept(GMissileBlock.G_MISSILE_BLOCK_ITEM.get());

//                output.accept(ModItems.MISSILE.get());
            }).build());




}
