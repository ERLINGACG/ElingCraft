package com.erling.erlingcraft.block_entity;


import com.erling.erlingcraft.register.block.ProxyBlockRegister;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class ProxyBlockEntity extends BlockEntity {

    private int index = 0;

    private final Map<String, IPeripheral> peripherals = new ConcurrentHashMap<>();

    public Map<String, BlockPos> proxyPos() {
        return proxyPos;
    }

    private final Map<String,BlockPos> proxyPos = new ConcurrentHashMap<>();

    public String block_id;


    public ProxyBlockEntity(BlockPos pos, BlockState state) {
        super(ProxyBlockRegister.PROXY_BLOCK_ENTITY.get(), pos, state);
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        block_id = "proxy_" + x + "_" + y + "_" + z;
    }

    public ProxyBlockEntity setIndex(int index) {
        this.index = index;
        return this;
    }

    public int getIndex() {
        return index;
    }

    public boolean setPeripheral(String name, IPeripheral peripheral, BlockPos pos) {

        proxyPos.put(name, pos);
        peripherals.put(name, peripheral);
        setChanged();
        return true;
    }

    public Map<String, IPeripheral> getPeripherals() {
        return peripherals;
    }

    public void clearPeripherals() {
        synchronized (this) {
            proxyPos.clear();
            peripherals.clear();
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("index", this.index);
        tag.putString("block_id", this.block_id);

        ListTag linksTag = new ListTag();
        this.proxyPos.forEach((name, pos) -> {
            CompoundTag linkTag = new CompoundTag();
            linkTag.putString("name", name);
            linkTag.putInt("x", pos.getX());
            linkTag.putInt("y", pos.getY());
            linkTag.putInt("z", pos.getZ());
            linksTag.add(linkTag);
        });
        tag.put("links", linksTag);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.index = tag.getInt("index");
        ListTag linksTag = tag.getList("links", Tag.TAG_COMPOUND);
        for(int i = 0; i < linksTag.size(); i++){
            var compound = linksTag.getCompound(i);
            var pos=new BlockPos(
                    compound.getInt("x"),
                    compound.getInt("y"),
                    compound.getInt("z")
            );
            String name = compound.getString("name");
            proxyPos.put(name, pos);
        }

    }


    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            proxyPos.forEach(
                    (key, value) -> {
                        IPeripheral peripheral = level.getCapability(
                                PeripheralCapability.get(),
                                value,
                                null
                        );
                        if(peripheral != null){
                            peripherals.put(key, peripheral);
                        }else{
                            proxyPos.remove(key);
                            this.index--;
                        }
                    }
            );
        }
    }


    public boolean removePeripheral(String name) {
        if(!proxyPos.containsKey(name)){
            return false;
        }
        proxyPos.remove(name);
        peripherals.remove(name);
        setChanged();
        return true;
    }
}
