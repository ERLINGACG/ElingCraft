package org.erling.elingcraft.alg.controller;

import net.minecraft.world.entity.Entity;
import org.erling.elingcraft.cbc.CannonMountPeripheral;



public class AttackController {

    public static void testAttack(
             CannonMountPeripheral cannonMountPeripheral,
             Entity entity
    ){
        cannonMountPeripheral.upDatePos();
        var selfX = cannonMountPeripheral.selfX();
        var selfY = cannonMountPeripheral.selfY();
        var selfZ = cannonMountPeripheral.selfZ();

        int tickX = cannonMountPeripheral.tickCompensation().tickX();
        int tickY = cannonMountPeripheral.tickCompensation().tickY();
        int tickZ = cannonMountPeripheral.tickCompensation().tickZ();

        double entityEyeX = entity.getEyePosition().x() + entity.getDeltaMovement().x() * tickX;
        double entityEyeY = entity.getEyePosition().y() + entity.getDeltaMovement().y() * tickY;
        double entityEyeZ = entity.getEyePosition().z() + entity.getDeltaMovement().z() * tickZ;

        double rawDx = entityEyeX - selfX;
        double rawDy = entityEyeY - (selfY + 2); // 保留你的炮口+2高度偏移
        double rawDz = entityEyeZ - selfZ;
        double rawDistance = Math.sqrt(rawDx * rawDx + rawDy * rawDy + rawDz * rawDz);


        final double BULLET_SPEED = 44.0 / 20;
        double flightTime = rawDistance / BULLET_SPEED; // 飞行时间 = 距离 / 子弹速度

        double predictTargetX = entityEyeX + entity.getDeltaMovement().x() * flightTime;
        double predictTargetY = entityEyeY + entity.getDeltaMovement().y() * flightTime;
        double predictTargetZ = entityEyeZ + entity.getDeltaMovement().z() * flightTime;

        double dx = predictTargetX - selfX;
        double dy = predictTargetY - (selfY + 2);
        double dz = predictTargetZ - selfZ;

        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        double targetPitch = Math.toDegrees(Math.atan2(dy, horizontalDistance));


        cannonMountPeripheral.setYawPid((float)targetYaw);
        cannonMountPeripheral.setPitchPid((float)targetPitch);



    }

    public  record AttackTickComponent(int tickX, int tickY, int tickZ){}


}
