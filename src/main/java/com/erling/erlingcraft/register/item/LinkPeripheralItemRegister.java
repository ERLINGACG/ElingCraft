package com.erling.erlingcraft.register.item;

import com.erling.erlingcraft.item.LinkPeripheralItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.erling.erlingcraft.register.IRegisterFac.ITEMS;

public class LinkPeripheralItemRegister {
    public static final DeferredItem<Item> LINK_PERIPHERAL_ITEM =
            ITEMS.register("link_peripheral",
                    () -> new LinkPeripheralItem(new Item.Properties()));

    public static void register() {
    }

}
