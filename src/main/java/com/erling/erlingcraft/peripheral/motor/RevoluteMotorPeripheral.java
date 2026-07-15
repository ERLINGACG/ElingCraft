package com.erling.erlingcraft.peripheral.motor;

import com.verr1.synaxis.content.blocks.motor.DynamicJointMotorBlockEntity;
import com.verr1.synaxis.content.blocks.motor.DynamicRevoluteMotorBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import static com.erling.erlingcraft.Erlingcraft.LOGGER;

public class RevoluteMotorPeripheral implements IPeripheral {



    private final DynamicRevoluteMotorBlockEntity motor;

    private final Level level;
    private final BlockPos pos;
    private final String type;

    public RevoluteMotorPeripheral( Level level, BlockPos pos, String type,DynamicRevoluteMotorBlockEntity motor) {
        this.motor = motor;
        this.level = level;
        this.pos = pos;
        this.type = type;
    }

    public DynamicRevoluteMotorBlockEntity motor() {
        return motor;
    }

    @LuaFunction
    public double getAngle() {
        return MotorOperationKt.getMotorAngle(this);
    }

    @LuaFunction
    public void setAngle(double angle) {
        MotorOperationKt.setMotorAngle(this, angle);
    }

    @LuaFunction
    public void setLock(boolean lock) {
        MotorOperationKt.setMotorLock(this, lock);
    }

    @LuaFunction
    public void setAngleMode(boolean enabled) {
        MotorOperationKt.setMotorAngleMode(this, enabled);
    }

    @Override
    public String getType() {
        return "revolute_motor";
    }

    @Override
    public boolean equals(IPeripheral iPeripheral) {
        return iPeripheral instanceof RevoluteMotorPeripheral  p
                && p.pos.equals(this.pos)
                && p.type.equals(this.type);
    }

    public static void register(RegisterCapabilitiesEvent event) {
        try {
            var motorType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(
                    ResourceLocation.fromNamespaceAndPath("synaxis", "dynamic_revolute_motor")
            );
            if (motorType != null) {
                event.registerBlockEntity(
                        PeripheralCapability.get(),
                        motorType,
                        (blockEntity, side) -> new RevoluteMotorPeripheral(
                                blockEntity.getLevel(), blockEntity.getBlockPos(),
                                "revolute_motor", (DynamicRevoluteMotorBlockEntity) blockEntity)
                );
                LOGGER.info("Revolute motor peripheral registered");
            } else {
                LOGGER.warn("Synaxis dynamic_revolute_motor block entity type not found, skipping peripheral registration");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to register revolute motor peripheral: {}", e.getMessage());
        }
    }
}
