package org.erling.elingcraft.oc2.block;

import li.cil.oc2.api.bus.device.vm.VMDevice;
import li.cil.oc2.api.bus.device.vm.VMDeviceLoadResult;
import li.cil.oc2.api.bus.device.vm.context.VMContext;
import li.cil.oc2.common.blockentity.ModBlockEntity;
import li.cil.oc2.common.bus.device.DeviceGroup;
import li.cil.oc2.common.capabilities.Capabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.common.Mod;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jspecify.annotations.NonNull;

import static org.erling.elingcraft.ELingCraft.MODID;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class VMBlockEntity extends ModBlockEntity {


    public VMBlockEntity(BlockPos pos, BlockState state){
        super(VMBlockEntities.VM_BLOCK_ENTITY.get(), pos,state);
        // 5. 创建设备实例，绑定挂载状态回调（核心！参考原版 handleMountedChanged）
        this.vmBlockDevice = new VMBlockDevice(this, this::handleMountedChanged);

        // 6. 将设备添加到 DeviceGroup（原版添加了 monitorDevice 和 keyboardDevice）
        deviceGroup.addDevice(vmBlockDevice);
    }

    // 2. 设备分组（原版用 DeviceGroup 管理多个设备，这里先管理一个）
    private final DeviceGroup deviceGroup = new DeviceGroup(this);
    // 3. 你的设备实例（核心关联点）
    private final VMBlockDevice vmBlockDevice;

    // 4. 设备状态标记（参考原版的 isMounted/hasEnergy）
    private boolean isDeviceMounted = false;
    private boolean isPowered = false; // 可选：电源状态，按需添加

    private void handleMountedChanged(final boolean isMounted) {
        if (isMounted == this.isDeviceMounted || !isValid()) {
            return;
        }

        // 更新挂载状态
        this.isDeviceMounted = isMounted;

        // 9. 可选：同步到方块状态（比如点亮/熄灭指示灯，参考原版的 LIT 属性）
        if (level != null && !level.isClientSide() && level.isLoaded(getBlockPos())) {
            // 替换为你的方块属性（比如 VMBlock.LIT）
            // level.setBlock(getBlockPos(), getBlockState().setValue(VMBlock.LIT, isMounted), 3);

            // 10. 可选：发送网络包同步到客户端（参考原版的 MonitorStateMessage）
            // Network.sendToClientsTrackingBlockEntity(new VMStateMessage(this, isMounted), this);
        }

        // 标记数据变更，确保保存到存档
        setChanged();
    }
    @Override
    protected void collectCapabilities(final CapabilityCollector collector, @Nullable final Direction direction) {
        // 原版 MonitorBlockEntity 只在非正面方向暴露设备，你可以根据需要调整
        // 如果不需要方向限制，直接 offer 即可
        collector.offer(Capabilities.device(), deviceGroup);

        // 可选：如果你的设备需要能源，参考原版添加能源 Capability
        // if (Config.vmBlocksUseEnergy()) {
        //     collector.offer(Capabilities.energyStorage(), energy);
        // }
    }

    // 12. 状态控制方法（参考原版的 start/stop）
    public void start() {
        this.isPowered = true;
        setChanged();
    }

    public void stop() {
        this.isPowered = false;
        setChanged();
    }


    @Override
    protected void saveAdditional(final CompoundTag tag) {
        super.saveAdditional(tag);
        // 保存设备状态
        tag.putBoolean("isDeviceMounted", isDeviceMounted);
        tag.putBoolean("isPowered", isPowered);

        // 保存设备自身的 NBT 数据（参考原版）
        if (vmBlockDevice != null) {
            tag.put("vmBlockDeviceData", vmBlockDevice.serializeNBT());
        }
    }

    @Override
    public void load(final CompoundTag tag) {
        super.load(tag);
        // 恢复设备状态
        this.isDeviceMounted = tag.getBoolean("isDeviceMounted");
        this.isPowered = tag.getBoolean("isPowered");

        // 恢复设备自身的 NBT 数据
        if (tag.contains("vmBlockDeviceData")) {
            vmBlockDevice.deserializeNBT(tag.getCompound("vmBlockDeviceData"));
        }
    }

    // 14. 客户端同步（参考原版 getUpdateTag/handleUpdateTag）
    @Override
    public CompoundTag getUpdateTag() {
        final CompoundTag tag = super.getUpdateTag();
        tag.putBoolean("isDeviceMounted", isDeviceMounted);
        tag.putBoolean("isPowered", isPowered);
        return tag;
    }

    @Override
    public void handleUpdateTag(final CompoundTag tag) {
        super.handleUpdateTag(tag);
        this.isDeviceMounted = tag.getBoolean("isDeviceMounted");
        this.isPowered = tag.getBoolean("isPowered");
    }

    // 辅助方法（参考原版的 getter）
    public boolean isDeviceMounted() {
        return isDeviceMounted;
    }

    public boolean isPowered() {
        return isPowered;
    }

    public VMBlockDevice getVmBlockDevice() {
        return vmBlockDevice;
    }


//    @Override
//    public void deserializeNBT(CompoundTag nbt) {
//        super.deserializeNBT(nbt);
//    }
//
//    @Override
//    public @NonNull CompoundTag serializeNBT() {
//        return super.serializeNBT();
//    }
}
