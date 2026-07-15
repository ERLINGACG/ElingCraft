package com.erling.erlingcraft.ccapi.terrain;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.LuaFunction;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Supplier;

public class ScanTerrain implements ILuaAPI {

    private final IComputerSystem computerSystem;

    // Pending large-scan state so it can continue across ticks
    Object pendingScan = null;

    public ScanTerrain(Supplier<IComputerSystem> computerSystemSupplier) {
        this.computerSystem = computerSystemSupplier.get();
    }

    @Override
    public String @NotNull [] getNames() {
        return new String[]{"erling_terrain"};
    }

    @LuaFunction
    public Map<String, Object> scanHeightMap(int x1, int z1, int x2, int z2) {
        return ScanTerrainKt.scanHeightMap(this.computerSystem, this, x1, z1, x2, z2);
    }

    @LuaFunction
    public Map<String, Object> scanRadius(double radius) {
        return ScanTerrainKt.scanRadius(this.computerSystem, this, radius);
    }

    /**
     * Call from Lua to continue a partial scan.
     * Returns the final merged result, or another partial if more work remains.
     */
    @LuaFunction
    public Map<String, Object> continueScan() {
        if (pendingScan == null) return Map.of("error", "no pending scan");
        return ScanTerrainKt.continueScan(this.computerSystem, this);
    }
}
