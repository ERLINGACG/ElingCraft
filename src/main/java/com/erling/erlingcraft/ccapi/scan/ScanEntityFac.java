package com.erling.erlingcraft.ccapi.scan;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.ILuaAPIFactory;
import org.jetbrains.annotations.NotNull;

public class ScanEntityFac implements ILuaAPIFactory {
    @Override
    public ILuaAPI create(@NotNull IComputerSystem computerSystem) {
        return new ScanEntity(() -> computerSystem);
    }
}
