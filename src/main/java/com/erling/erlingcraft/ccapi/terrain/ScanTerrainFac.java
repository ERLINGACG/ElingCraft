package com.erling.erlingcraft.ccapi.terrain;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.ILuaAPIFactory;
import org.jetbrains.annotations.NotNull;

public class ScanTerrainFac implements ILuaAPIFactory {
    @Override
    public ILuaAPI create(@NotNull IComputerSystem computerSystem) {
        return new ScanTerrain(() -> computerSystem);
    }
}
