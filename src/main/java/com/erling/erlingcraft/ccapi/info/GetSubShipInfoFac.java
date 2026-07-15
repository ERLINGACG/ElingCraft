package com.erling.erlingcraft.ccapi.info;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.ILuaAPIFactory;
import org.jetbrains.annotations.NotNull;

public class GetSubShipInfoFac implements ILuaAPIFactory {

    @Override
    public ILuaAPI create(@NotNull IComputerSystem iComputerSystem) {
        return new GetSubShipInfo(() -> iComputerSystem);
    }
}
