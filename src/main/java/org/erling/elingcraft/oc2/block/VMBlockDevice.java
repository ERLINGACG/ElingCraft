package org.erling.elingcraft.oc2.block;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import li.cil.oc2.api.bus.device.vm.VMDevice;
import li.cil.oc2.api.bus.device.vm.VMDeviceLoadResult;
import li.cil.oc2.api.bus.device.vm.context.VMContext;
import li.cil.oc2.common.Constants;
import li.cil.oc2.common.bus.device.util.IdentityProxy;
import li.cil.oc2.common.bus.device.util.OptionalAddress;
import li.cil.oc2.common.util.NBTTagIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.NonNull;

public class VMBlockDevice extends IdentityProxy<BlockEntity> implements VMDevice {

    // NBT序列化标签名（保持和MonitorDevice一致的命名规范）
    private static final String ADDRESS_TAG_NAME = "address";
    // 挂载状态变更回调
    private final BooleanConsumer onMountedChanged;
    // 可选地址管理（OC2标准的地址管理工具）
    private final OptionalAddress address = new OptionalAddress();
    // 标记设备是否成功初始化
    private boolean isDeviceAllocated = false;

    private VMContext vmContext;
    public VMBlockDevice(final BlockEntity identity, final BooleanConsumer onMountedChanged) {
        super(identity);
        this.onMountedChanged = onMountedChanged;
    }

//    private VMMemoryAccess memoryAccess;

    @Override
    public @NonNull VMDeviceLoadResult mount(@NonNull VMContext vmContext) {
        if (!allocateDevice(vmContext)) {
            return VMDeviceLoadResult.fail(); // 资源分配失败则挂载失败
        }
        this.vmContext = vmContext;

        System.out.println("VMBlockDevice mounted");
        onMountedChanged.accept(true);

        return VMDeviceLoadResult.success();
    }

    @Override
    public void unmount() {
        releaseDeviceResources();
        this.vmContext= null;
    }

    @Override
    public void dispose() {
        // 清空地址
        address.clear();
        // 释放所有持久化资源（比如文件、Blob存储等）
        // 如果你的设备有持久化资源，在这里清理
    }

    // ========== 可选：NBT序列化/反序列化（保存设备状态） ==========
    @Override
    public @NonNull CompoundTag serializeNBT() {
        final CompoundTag tag = new CompoundTag();
        // 保存地址信息（如果有）
        if (address.isPresent()) {
            tag.putLong(ADDRESS_TAG_NAME, address.getAsLong());
        }
        // 可以在这里添加你自己的设备状态字段
        return tag;
    }

    @Override
    public void deserializeNBT(final CompoundTag tag) {
        // 恢复地址信息
        if (tag.contains(ADDRESS_TAG_NAME, NBTTagIds.TAG_LONG)) {
            address.set(tag.getLong(ADDRESS_TAG_NAME));
        }
        // 恢复你自己的设备状态字段
    }

    private boolean allocateDevice(final VMContext vmContext) {
        // 示例：申请内存（参考MonitorDevice的逻辑）
        // 根据你的设备需求调整内存大小（OC2中以PAGE_SIZE为单位）

        if (!vmContext.getMemoryAllocator().claimMemory(Constants.PAGE_SIZE)) {
            System.out.println("allocateDevice 失败：内存申请失败");
            return false; // 内存申请失败
        }



        // ========== 核心逻辑：初始化你的设备 ==========
        // 这里替换为你自己的设备初始化代码，比如：
        // - 初始化寄存器
        // - 绑定硬件接口
        // - 打开文件/网络连接等
        // ===========================================

        isDeviceAllocated = true;
        return true;
    }

    private void releaseDeviceResources() {
        if (!isDeviceAllocated) {
            return; // 未分配资源，直接返回
        }

        // ========== 核心逻辑：释放你的设备资源 ==========
        // 这里替换为你自己的资源释放代码，比如：
        // - 释放内存
        // - 关闭文件/网络连接
        // - 清理硬件接口等
        // ===========================================

        // 清空地址占用
        address.clear();
        // 标记设备未分配
        isDeviceAllocated = false;
    }
}
