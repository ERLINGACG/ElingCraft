package com.erling.erlingcraft.register;

import com.erling.erlingcraft.Erlingcraft;
import com.erling.erlingcraft.register.block.ProxyBlockRegister;
import com.erling.erlingcraft.register.item.LinkPeripheralItemRegister;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.erling.erlingcraft.register.IRegisterFac.CREATIVE_MODE_TABS;

public class CreativeModeTabRegister {

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ERLINGCRAFT_TAB =
            CREATIVE_MODE_TABS.register("erlingcraft_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.literal("ErlingCraft"))
                            .icon(LinkPeripheralItemRegister.LINK_PERIPHERAL_ITEM::toStack)
                            .displayItems((parameters, output) -> {
                                output.accept(LinkPeripheralItemRegister.LINK_PERIPHERAL_ITEM.get());
                                output.accept(ProxyBlockRegister.PROXY_BLOCK_ITEM.get());
                            })
                            .build()
            );

    public static void register() {
    }
}
