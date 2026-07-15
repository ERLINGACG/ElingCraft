package com.erling.erlingcraft.ccapi.examp;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.ILuaAPIFactory;
import org.jetbrains.annotations.NotNull;

public class LuaApiFac implements ILuaAPIFactory {


    @Override
    public ILuaAPI create(@NotNull IComputerSystem iComputerSystem) {
        return new LuaApiForEring(() -> iComputerSystem);
    }
}
