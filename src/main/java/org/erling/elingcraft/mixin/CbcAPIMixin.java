package org.erling.elingcraft.mixin;

import dan200.computercraft.api.lua.LuaFunction;
import net.minecraft.client.gui.screens.TitleScreen;
import org.erling.elingcraft.test.cbc.CbcPeripheral;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(CbcPeripheral.class)
public class CbcAPIMixin {


    @LuaFunction
    public void test2(){
        System.out.println("mixin to test2");
    }
}
