package org.erling.elingcraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;

@Mixin(value = CannonMountBlockEntity.class,remap = false) //第三方模组无需映射
public interface CannonMountBlockEntityAccessor {
    @Accessor("cannonYaw") // 注解参数：目标类的私有字段名，必须完全一致！
    float getCannonYaw();  // 读：获取私有变量 cannonYaw


    @Accessor("cannonPitch") // 注解参数：目标类的私有字段名，必须完全一致！
    float getCannonPitch();  // 读：获取私有变量 cannonPitch

}
