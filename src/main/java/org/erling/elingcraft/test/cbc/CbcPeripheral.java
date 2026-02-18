package org.erling.elingcraft.test.cbc;

import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import org.erling.elingcraft.mixin.CannonMountBlockEntityAccessor;
import org.jspecify.annotations.Nullable;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;

public class CbcPeripheral implements IPeripheral {
    @Override
    public String getType() {
        return "cbc_test";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof CbcPeripheral o && cbc == o.cbc;
    }

    private final CannonMountBlockEntity cbc;
    private final CannonMountBlockEntityAccessor accessor;
    public CbcPeripheral(CannonMountBlockEntity cbc){
        this.cbc = cbc;
        this.accessor = (CannonMountBlockEntityAccessor) cbc;
    }

    @LuaFunction
    public void test1(){
        System.out.println("hello cbc");
    }

    @LuaFunction
    public void test2() {
        System.out.println("hello cbc from test2");
    }

    @LuaFunction
    public void test3() {
        System.out.println(cbc.getDisplayPitch());
    }

    @LuaFunction
    public void test4() {
        System.out.println(accessor.getCannonYaw());
    }
}
