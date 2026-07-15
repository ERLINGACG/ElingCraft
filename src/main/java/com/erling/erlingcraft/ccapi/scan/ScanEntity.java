package com.erling.erlingcraft.ccapi.scan;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.LuaFunction;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ScanEntity implements ILuaAPI {

    private final IComputerSystem computerSystem;

    public ScanEntity(Supplier<IComputerSystem> computerSystemSupplier) {
        this.computerSystem=computerSystemSupplier.get();
    }

    @Override
    public String @NotNull [] getNames() {
        return new String[]{"erling_scan"};
    }

    @LuaFunction
    public List<Map<String, Object>> scanShip(double radius) {
        return ScanEntityKt.getShips(this.computerSystem, radius);
    }

    @LuaFunction
    public List<Map<String, Object>> scanEntityForDetail(double radius) {
        return ScanEntityKt.getEntitiesForDetail(this.computerSystem, radius);
    }

    @LuaFunction
    public List<Map<String, Object>> scanEntityForSimple(double radius) {
        return ScanEntityKt.getEntitiesForSimple(this.computerSystem, radius);
    }
}
