package org.erling.elingcraft.mixin;

import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static org.erling.elingcraft.data.res.DeferredResource.ITEMS;
import static org.erling.elingcraft.data.res.DeferredResource.SOUND_EVENTS;

@Mixin(TitleScreen.class)
public class SimpleMixin {

    @Inject(at = @At("HEAD"), method = "init()V")
    private void init(CallbackInfo info) {
        System.out.println("[ELingCraft Mixin] 标题屏幕初始化！");
        ITEMS.getEntries().forEach(entry -> {
            if (entry.getKey() != null) {
                System.out.println("已注册物品：" + entry.getKey().location());
            }
        });
        SOUND_EVENTS.getEntries().forEach(entry -> {
            if (entry.getKey() != null) {
                System.out.println("已注册音效：" + entry.getKey().location());
            }
        });
    }
}