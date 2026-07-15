package com.erling.erlingcraft.peripheral.drivebywire;

import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import edn.stratodonut.drivebywire.WireBlocks;
import edn.stratodonut.drivebywire.compat.ControllerSignalStore;
import edn.stratodonut.drivebywire.wire.MultiChannelWireSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

import static com.erling.erlingcraft.Erlingcraft.LOGGER;

public class DriveByWirePeripheral implements IPeripheral {

    public static final String TYPE_CONTROLLER_HUB = "dbw_controller_hub";
    public static final String TYPE_TWEAKED_HUB = "dbw_tweaked_hub";

    private final Level level;
    private final BlockPos pos;
    private final String type;

    public DriveByWirePeripheral(Level level, BlockPos pos, String type) {
        this.level = level;
        this.pos = pos;
        this.type = type;
    }

    @Override
    public @NotNull String getType() {
        return type;
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof DriveByWirePeripheral p
                && p.pos.equals(this.pos)
                && p.type.equals(this.type);
    }

    /**
     * 读取当前所有控制信号
     * @return channel -> 信号值 (0-100) 的映射
     */
    @LuaFunction
    public final Map<String, Integer> getSignals() {
//        System.out.println(ControllerSignalStore.getSignals(level, pos));
        return ControllerSignalStore.getSignals(level, pos);
    }

    /**
     * 写入一个控制信号
     * @param channel 通道名 (如 throttle, yaw, pitch, roll)
     * @param value   信号值 (0-100)
     */
    @LuaFunction
    public final void setSignal(String channel, int value) {
        ControllerSignalStore.setSignal(level, pos, channel, value);
    }

    /**
     * 清除所有控制信号
     */
    @LuaFunction
    public final void clearSignals() {
        ControllerSignalStore.clear(level, pos);
    }

    /**
     * 获取可用的信号通道列表
     * @return 通道名列表 (如 throttle, yaw, pitch, roll, button_a, ...)
     */
    @LuaFunction
    public final List<String> getChannels() {
        Block block = level.getBlockState(pos).getBlock();
        if (block instanceof MultiChannelWireSource source) {
            return source.wire$getChannels();
        }
        return List.of();
    }


    public static void register(RegisterCapabilitiesEvent event){
        try {
            event.registerBlock(
                    PeripheralCapability.get(),
                    (level, pos, state, blockEntity, side) ->
                            new DriveByWirePeripheral(level, pos, DriveByWirePeripheral.TYPE_CONTROLLER_HUB),
                    WireBlocks.CONTROLLER_HUB.get()
            );
            event.registerBlock(
                    PeripheralCapability.get(),
                    (level, pos, state, blockEntity, side) ->
                            new DriveByWirePeripheral(level, pos, DriveByWirePeripheral.TYPE_TWEAKED_HUB),
                    WireBlocks.TWEAKED_CONTROLLER_HUB.get()
            );
            LOGGER.info("DriveByWire peripheral capability registered");
        } catch (Exception e) {
            LOGGER.warn("DriveByWire not available, skipping peripheral registration: {}", e.getMessage());
        }
    }
}
