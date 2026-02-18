package org.erling.elingcraft.test.cc;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.ILuaAPIFactory;
import net.minecraftforge.fml.common.Mod;
import org.erling.elingcraft.ELingCraft;
import org.jspecify.annotations.NonNull;

@Mod.EventBusSubscriber(modid = ELingCraft.MODID)
public class TestAPIReg {
    static {
        // ✅ 核心注册代码：注册自定义的Lua API类
        // 注册后，Lua中就可以直接调用 ShipLuaAPI 里的所有@LuaFunction标记的方法
        ILuaAPIFactory factory=new ILuaAPIFactory() {
            @Override
            public @NonNull ILuaAPI create(IComputerSystem computer) {
                return new TestCCAPI(computer);
            }
        };
        ComputerCraftAPI.registerAPIFactory(factory);
    }
}
