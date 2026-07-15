package com.erling.erlingcraft.peripheral.proxy;

import com.erling.erlingcraft.block_entity.ProxyBlockEntity;
import com.erling.erlingcraft.register.block.ProxyBlockRegister;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static org.apache.logging.log4j.Level.getLevel;

public class ProxyPeripheral implements IPeripheral {


    private final ProxyBlockEntity blockEntity;

    public ProxyPeripheral(ProxyBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    @Override
    public @NotNull String getType() {
        return "proxy";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof ProxyPeripheral proxy && proxy.blockEntity == blockEntity;
    }

    @LuaFunction()
    public Map<String, IPeripheral> getLinks() {
        return this.blockEntity.getPeripherals();
    }

    @LuaFunction
    public IPeripheral getPeripheral(String name) {
        return ProxyOperationKt.getPeripheral(this.blockEntity,name);
    }



    @LuaFunction
    public boolean clear() {
        this.blockEntity.clearPeripherals();
        return true;
    }

    @LuaFunction
    public boolean removeLink(String name){
        return blockEntity.removePeripheral(name);
    }

    @LuaFunction
    public String getID(){
        System.out.println("block proxyPos: "+blockEntity.proxyPos());
        for(var v: blockEntity.proxyPos().entrySet()){
            System.out.println("name: "+v.getKey()+" pos: "+v.getValue());

            if (blockEntity.getLevel() != null && !blockEntity.getLevel().isClientSide) {
                System.out.println("peripheral: "+blockEntity.getPeripherals());
            }
        }
        return blockEntity.block_id;
    }


    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                PeripheralCapability.get(),
                ProxyBlockRegister.PROXY_BLOCK_ENTITY.get(),
                (blockEntity, side) ->
                        new ProxyPeripheral(blockEntity
                )
        );
    }
}
