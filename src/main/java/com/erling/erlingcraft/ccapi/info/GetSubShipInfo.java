package com.erling.erlingcraft.ccapi.info;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.LuaFunction;
import dev.ryanhcode.sable.Sable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Supplier;

public class GetSubShipInfo implements ILuaAPI {

    public GetSubShipInfo(Supplier<IComputerSystem> computerSystemSupplier){
        this.computerSystem=computerSystemSupplier.get();
    }

    @Override
    public String @NotNull [] getNames() {
        return new String[]{"erling_ship"};
    }

    private final IComputerSystem computerSystem;

    @LuaFunction
    public Map<String, Object> getThisPos() {
        return GetInfoKt.getShipPos(this.computerSystem);
    }

    @LuaFunction
    public Map<String, Object> getThisPosture() {
        return GetInfoKt.getSubLevelInfo(this.computerSystem);
    }
}
