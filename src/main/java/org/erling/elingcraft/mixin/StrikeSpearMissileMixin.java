package org.erling.elingcraft.mixin;


import net.mcreator.crustychunks.entity.StrikeSpearProjectileEntity;
import net.mcreator.crustychunks.procedures.LargeHEATHitProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StrikeSpearProjectileEntity.class)
public  class StrikeSpearMissileMixin {
    // 核心：注入到导弹的 tick/m_8119_ 方法里，执行时机是方法执行完super之后
    @Inject(method = "m_8119_", remap = false, at = @At("HEAD"))
    private void printMissileFlightLog(CallbackInfo ci) {
        StrikeSpearProjectileEntity missile = (StrikeSpearProjectileEntity) (Object) this;
        Level world = missile.level();
        if (!world.isClientSide()) {
            // 每10刻打印一次飞行坐标+状态
            AABB box = new AABB(
                    missile.getX() - 100,
                    missile.getY() - 100,
                    missile.getZ() - 100,
                    missile.getX() + 100,
                    missile.getY() + 100,
                    missile.getZ() + 100
            );
            List<Entity> entities = world.getEntitiesOfClass(Entity.class, box);
            System.out.println("导弹当前位置：" + missile.position());
            entities.forEach(entity -> {
                if (entity instanceof Phantom) {
                    System.out.println("检测到怪物：" + entity);
                    // 1. 获取导弹当前位置 + 怪物的胸口位置（瞄准更精准）
                    Vec3 missilePos = missile.position();
                    Vec3 targetPos = entity.position().add(0, entity.getEyeHeight() / 2, 0);
                    // 2. 计算：导弹 → 怪物 的方向（归一化，不改变导弹速度）
                    Vec3 targetDirection = targetPos.subtract(missilePos).normalize();
                    // 3. 核心：平滑转向！导弹慢慢飞向目标，不会瞬移，手感极佳
                    Vec3 currentSpeed = missile.getDeltaMovement();
                    Vec3 newSpeed = currentSpeed.lerp(targetDirection, 0.5F);
                    missile.setDeltaMovement(newSpeed);
                    if (missile.distanceTo(entity) < 10) {
                        System.out.println("导弹击中了怪物：" + entity);
                        LargeHEATHitProcedure.execute(world, missile.getX(), missile.getY(), missile.getZ(), missile);
                        missile.discard();
                        // 4. 碰撞检测：如果距离小于2，就认为导弹击中了怪物
                    }
                }
            });
            // 只在服务端打印，避免刷屏
        }
    }
}
