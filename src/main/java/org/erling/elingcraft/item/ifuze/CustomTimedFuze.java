package org.erling.elingcraft.item.ifuze;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.erling.elingcraft.alg.cbc.NearestDistancePriority;
import rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile;
import rbasamoyai.createbigcannons.munitions.autocannon.bullet.MachineGunProjectile;
import rbasamoyai.createbigcannons.munitions.big_cannon.FuzedBigCannonProjectile;
import rbasamoyai.createbigcannons.munitions.fuzes.FuzeItem;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class CustomTimedFuze extends FuzeItem {
    // 引信的基础属性：比如延时时间（单位：游戏刻，20刻=1秒 → 100刻=5秒）
    public static final int DETONATION_DELAY = 100;

    // 构造方法：传入 Item.Properties，和普通物品一致
    public CustomTimedFuze(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onProjectileTick(ItemStack fuzeStack, AbstractCannonProjectile projectile) {
        // 关键：强转成子类，才能使用倒计时相关方法（必加！）
//        if (!(projectile instanceof FuzedBigCannonProjectile fuzedProjectile)
//
//        ) {
//            return false;
//        }


        Level level = projectile.level();
        // 必加：客户端/服务端分离，只在服务端打印+执行逻辑，坐标精准，不重复打印
        if (level.isClientSide) {
            return false;
        }

        // ✅ 打印坐标，现在一定会输出！
         Vec3 pos = projectile.position();
//        System.out.println("CustomTimedFuze onProjectileTick: " + pos);
        return tickAttack(projectile);
        // 你的原有逻辑完全不变，只是把projectile换成fuzedProjectile
//        if ((projectile instanceof FuzedBigCannonProjectile fuzedProjectile)) {
//            int currentCountdown = fuzedProjectile.getExplosionCountdown();
//            if (currentCountdown == -1) {
//                fuzedProjectile.setExplosionCountdown(DETONATION_DELAY);
//                return false;
//            }
//            return currentCountdown == 0;
//        }
//        if (projectile instanceof MachineGunProjectile fuzedProjectile) {
//            int currentCountdown = fuzedProjectile.getPersistentData().getInt("MG_EXPLODE_CD");
//            if (currentCountdown == -1) {
//                fuzedProjectile.getPersistentData().putInt("MG_EXPLODE_CD", DETONATION_DELAY);
//                System.out.println("机炮弹 初始化倒计时: " + DETONATION_DELAY);
//                return false;
//            }
//            fuzedProjectile.getPersistentData().putInt("MG_EXPLODE_CD", currentCountdown - 1);
//            System.out.println("机炮弹 坐标: " + pos + " 剩余爆炸刻数: " + (currentCountdown-1));
//            // 倒计时归0，返回true引爆
//            return currentCountdown - 1 == 0;
//        }

//        return false;
    }

    String targetValue = "";
    public static  String targetType = "";
    long   lastTrackTime = 0;

    public boolean tickAttack(AbstractCannonProjectile projectile){
        Level level = projectile.level();
        Vec3 projectilePos = projectile.position();

        AABB scanBox = new AABB(
                projectilePos.x - 100,
                projectilePos.y - 100,
                projectilePos.z - 100,
                projectilePos.x + 100,
                projectilePos.y + 100,
                projectilePos.z + 100
        );
        Predicate<Entity> condition = entity -> Objects.equals(entity.getEncodeId(), targetType);
        List<Entity> phantomList = level.getEntities((Entity) null, scanBox, condition);
        System.out.println("CustomTimedFuze tickAttack: " + phantomList.size());
        System.out.println("CustomTimedFuze tickAttack: " + targetType);
        if (phantomList.isEmpty()) {
            return false;
        }
        if (Objects.equals(targetValue, "")){
            targetValue = phantomList.get(
                    NearestDistancePriority.findNearestIndex(phantomList, (int) projectilePos.x, (int) projectilePos.y, (int) projectilePos.z)
            ).getUUID().toString();
        }

        boolean isTargetSet = false;
        for(Entity phantom : phantomList){

            System.out.println("CustomTimedFuze tickAttack: " + phantom);
            if (phantom != projectile.getOwner() &&
                    phantom.getUUID().toString().equals(targetValue)
            ) {
                isTargetSet = setTarget(phantom, projectile);
                if (!phantom.isAlive() ) {
                    System.out.println("unset target");
                    targetValue = "";
//                    return !( projectile instanceof MachineGunProjectile );
                }
            }
        }
        return isTargetSet;
    }

    public static final double TRACK_POWER = 16D;
    public static final double MIN_SPEED = 10D;

    public boolean setTarget(Entity phantom, AbstractCannonProjectile projectile){
        Vec3 projectilePos = projectile.position();
        Vec3 targetPos = phantom.getEyePosition(); // 瞄准幻翼的头部，命中率更高
        Vec3 trackDir = targetPos.subtract(projectilePos).normalize();

        // 2. 平滑修正飞行方向：当前方向 + 追踪方向 × 追踪强度
        Vec3 currentMotion = projectile.getDeltaMovement();
        // 保底速度：防止失速，不穿模

        Vec3 newMotion = currentMotion.add(trackDir.scale(TRACK_POWER)).normalize();

        if (currentMotion.length() < MIN_SPEED) {
            currentMotion = currentMotion.normalize().scale(MIN_SPEED);
        }

        newMotion = newMotion.scale(currentMotion.length());
// 4. 应用新的飞行方向 → 炮弹开始追幻翼
        projectile.setDeltaMovement(newMotion);
        // 5. 让炮弹朝向和飞行方向一致（视觉效果更自然）
        projectile.setYRot((float) (Math.atan2(newMotion.x, newMotion.z) * 180 / Math.PI));
        projectile.setXRot((float) (Math.atan2(newMotion.y, newMotion.horizontalDistance()) * 180 / Math.PI));
        projectile.yRotO = projectile.getYRot();
        projectile.xRotO = projectile.getXRot();

        boolean nearDetonate = projectile.distanceTo(phantom) < 6D;
        if (nearDetonate) targetValue = ""; // 爆炸后清空锁定
        return nearDetonate;
    }

    @Override
    public boolean canLingerInGround(ItemStack fuzeStack, AbstractCannonProjectile projectile) {
        return false; // 落地/碰撞 立刻爆炸，不再原地倒计时
    }

    @Override
    public boolean onProjectileImpact(ItemStack stack, AbstractCannonProjectile projectile, HitResult hitResult, AbstractCannonProjectile.ImpactResult impactResult, boolean baseFuze) {
        // 不管撞什么，只要碰撞就爆炸！
        targetValue = ""; // 爆炸后清空锁定
        return !(projectile instanceof MachineGunProjectile);
    }



//    public boolean onProjectileImpact(ItemStack fuzeStack, FuzedBigCannonProjectile projectile,
//                                      HitResult hitResult, AbstractCannonProjectile.ImpactResult impactResult,
//                                      boolean isBaseFuze) {
//        return false;
//    }



    // ========== 辅助方法：落地后是否停留 ==========
    // 对应 FuzedBigCannonProjectile.canLingerInGround()
    // 定时引信：落地后继续倒计时 → 返回true

    public boolean canLingerInGround(ItemStack fuzeStack, FuzedBigCannonProjectile projectile) {
        return true;
    }

    // ========== 可选方法：添加目镜 tooltip 提示 ==========
    // 对应 FuzedBlockEntity.addToGoggleTooltip()，让玩家看到引信信息


    @Override
    public void addExtraInfo(List<Component> tooltip, boolean isPlayerSneaking, ItemStack stack) {
        // 添加延时提示：5秒后引爆
        tooltip.add(Component.translatable("hello this a custom timed fuze", 5)
                .withStyle(ChatFormatting.GRAY));


    }


}
