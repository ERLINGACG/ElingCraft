package com.erling.erlingcraft.peripheral.motor;

import com.verr1.synaxis.content.blocks.motor.DynamicJointMotorBlockEntity;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

import static com.erling.erlingcraft.Erlingcraft.LOGGER;

public class JointMotorPeripheral implements IPeripheral {

    public DynamicJointMotorBlockEntity motor() {
        return motor;
    }

    private final DynamicJointMotorBlockEntity motor;

    private final Level level;
    private final BlockPos pos;
    private final String type;
    public JointMotorPeripheral(Level level, BlockPos pos, String type, DynamicJointMotorBlockEntity motor) {
        this.level = level;
        this.pos = pos;
        this.type = type;
        this.motor = motor;
    }

    @Override
    public String getType() {
        return "joint_motor";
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
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof JointMotorPeripheral p
                && p.pos.equals(this.pos)
                && p.type.equals(this.type);
    }

    public static void register(RegisterCapabilitiesEvent event) {
        try {
            var motorType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(
                    ResourceLocation.fromNamespaceAndPath("synaxis", "dynamic_joint_motor")
            );
            if (motorType != null) {
                event.registerBlockEntity(
                        PeripheralCapability.get(),
                        motorType,
                        (blockEntity, side) -> new JointMotorPeripheral(
                                blockEntity.getLevel(), blockEntity.getBlockPos(),
                                "joint_motor", (DynamicJointMotorBlockEntity) blockEntity)
                );
                LOGGER.info("Joint motor peripheral registered");
            } else {
                LOGGER.warn("Synaxis dynamic_joint_motor block entity type not found, skipping peripheral registration");
            }
        } catch (Exception e) {
            LOGGER.error("Failed to register joint motor peripheral: {}", e.getMessage());
        }
    }

}
