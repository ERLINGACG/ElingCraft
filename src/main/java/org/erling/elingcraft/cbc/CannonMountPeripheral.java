package org.erling.elingcraft.cbc;

import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.common.Mod;
import org.erling.elingcraft.alg.cbc.NearestDistancePriority;
import org.erling.elingcraft.alg.cbc.Normalization;
import org.erling.elingcraft.alg.controller.AttackController;
import org.erling.elingcraft.alg.controller.PidController;
import org.erling.elingcraft.data.rec.CbcTickCompensation;
import org.erling.elingcraft.data.rec.PidValue;
import org.erling.elingcraft.data.rec.SelfPos;
import org.erling.elingcraft.item.arm.TestGlass;
import org.erling.elingcraft.mixin.CannonMountBlockEntityAccessor;
import org.erling.elingcraft.utils.ship.ShipEulerAngles;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountInterfaceBlockEntity;

import java.util.*;
import java.util.function.Predicate;


@Mod.EventBusSubscriber
public class CannonMountPeripheral implements IPeripheral {

    private final CannonMountBlockEntity cannonMount;

    private final CannonMountBlockEntityAccessor accessor;






    private SelfPos selfPos;

    private CbcTickCompensation tickCompensation;

    private PidValue pidYaw   = new PidValue(0,0,0);

    private PidValue pidPitch = new PidValue(0,0,0);

    private final Ship  selfShip;

    private final Level    level;


    private boolean isAutoMode=false;

    public CannonMountPeripheral(CannonMountBlockEntity cannonMount) {

        this.cannonMount = cannonMount;
        this.accessor = (CannonMountBlockEntityAccessor) cannonMount;

        var pos  = cannonMount.getBlockPos();
        this.selfPos = new SelfPos(pos.getX(),pos.getY(),pos.getZ());

        this.level    = cannonMount.getLevel();
        this.selfShip = VSGameUtilsKt.getShipManagingPos(this.level,pos);
    }

    public double selfX() {
        return selfPos.x();
    }

    public double selfZ() {
        return selfPos.z();
    }

    public double selfY() {
        return selfPos.y();
    }

    public CbcTickCompensation tickCompensation() {
        return tickCompensation;
    }

    @LuaFunction
    public void upDatePos(){
        if(selfShip==null){
            return;
        }
        var pos = selfShip.getTransform().getPositionInWorld();
        selfPos = new SelfPos(
                (double) Math.round(pos.x() * 10) /10,
                (double) Math.round(pos.y() * 10) /10,
                (double) Math.round(pos.z() * 10) /10
        );
    }

    @LuaFunction
    public void setTickCompensation(int tickX,int tickY,int tickZ){
        tickCompensation = new CbcTickCompensation(tickX,tickY,tickZ);
    }

    @LuaFunction
    public void setPidValueYaw(double kp,double ki,double kd){
        pidYaw = new PidValue(kp,ki,kd);
    }

    @LuaFunction
    public void setPidValuePitch(double kp,double ki,double kd){
        pidPitch = new PidValue(kp,ki,kd);
    }


    @LuaFunction
    public void clearLockUUI(){
        targetUUID = "";
    }

    @LuaFunction
    public  void clearLockTime(){
        operateTime=0;
    }

    String targetUUID="" ;

    long operateTime = 0;


    boolean isFire = false;


    @LuaFunction
    public boolean isFire(){
        return isFire;
    }

    //0.1337秒/度
    @LuaFunction()
    public  void  Auto(
                      String EncodeID,
                      boolean attackAllMonster,
                      int range

    ) {
            long lastOperateTime = System.currentTimeMillis();
            if (operateTime==0){
                operateTime = lastOperateTime;
            }
            if (isAutoMode) {
                Predicate<Entity> condition = entity -> Objects.equals(entity.getEncodeId(), EncodeID);
                if(attackAllMonster){
                    condition = entity -> entity instanceof Monster;
                }
                AABB aabb = new AABB(
                        selfPos.x()-range,
                        selfPos.y()-range,
                        selfPos.z()-range,
                        selfPos.x()+range,
                        selfPos.y()+range,
                        selfPos.z()+range
                );

                List<Entity> entities = level.getEntities((Entity)null,aabb,condition);
                if (entities.isEmpty()){
                    isFire = false;
                    return ;
                }
                if(Objects.equals(targetUUID, "")){
                    targetUUID = entities.get(
                        NearestDistancePriority.findNearestIndex(
                                entities,(int)selfPos.x(),(int)selfPos.y(),(int)selfPos.z()
                        )
                    ).getUUID().toString();// 目标 实体的UUID
                }
                entities.forEach(entity -> {
                        if (entity.getUUID().toString().equals(targetUUID)){
                            System.out.println("lock entity :"+entity.getScoreboardName());
                            if(!entity.isAlive()){ // 死了就不攻击了
                                clearLockUUI();
                                clearLockTime();
                                isFire = false;
                                return ;
                            }else if(lastOperateTime-operateTime>=5000){
                                clearLockUUI();
                                clearLockTime();
                                isFire = false;
                                return ;
                            }
                            isFire = true;
                            AttackController.testAttack(this,
                                     entity
                            );
                        }
                    }
                );
            }
    }


    @LuaFunction
    public void HeadAimNoPos(String playerUUID){
        var player = level.getPlayerByUUID(UUID.fromString(playerUUID));
        if(player==null) return;

        var yaw = player.getYRot();
        var pitch = player.getXRot();

        this.setPitchPid(-1*pitch);
        this.setYawPid(yaw);

    }


    @LuaFunction
    public void AutoLink(
            String playerUUID,
            String entityType
    )  {
        try{
            var player = level.getPlayerByUUID(UUID.fromString(playerUUID));
            if (player != null) {
                System.out.println(player.getUUID());
                System.out.println(player.getScoreboardName());
            }
            if (player != null) {
                long lastOperateTime = System.currentTimeMillis();
                if (operateTime == 0) {
                    operateTime = lastOperateTime;
                }
                var entities = TestGlass.getEntitiesInPlayerSight(player, 10, 45);
                if (entities.isEmpty()) {
                    targetUUID = "";
                    System.out.println("no entity");
                    return;
                }
                if (Objects.equals(targetUUID, "")) {
                    targetUUID = entities.get(
                            NearestDistancePriority.findNearestIndex(
                                    entities, (int) selfPos.x(), (int) selfPos.y(), (int) selfPos.z()
                            )
                    ).getUUID().toString();// 目标 实体的UUID
                }

                entities.forEach(entity -> {
                    if (entity.getUUID().toString().equals(targetUUID)
                    ) {
                        if (!entity.isAlive()) { // 死了就不攻击了
                            clearLockUUI();
                            return;
                        } else if (lastOperateTime - operateTime >= 5000) {
                            clearLockUUI();
                            clearLockTime();
                            return;
                        }
                        AttackController.testAttack(this,
                              entity
                        );
                    }
                });

            }

            }catch (Exception e){
                System.out.println(e.getMessage());
            }

    }



    @LuaFunction
    public double getCannonYaw() {
        return accessor.getCannonYaw();
    }

    @LuaFunction
    public double getCannonPitch() {
        return accessor.getCannonPitch();
    }

    @LuaFunction
    public Map<String,Object> getPos(){
        this.upDatePos();
        return Map.of(
                "x",this.selfPos.x(),
                "y",this.selfPos.y(),
                "z",this.selfPos.z()
        );
    }

    @LuaFunction
    public boolean getAutoMode() {
        return isAutoMode;
    }

    @LuaFunction
    public void setAutoMode(boolean autoMode) {
        isAutoMode = autoMode;
    }

    @LuaFunction
    public void setSpeed(double speed){
        CannonMountInterfaceBlockEntity yawInterface = (CannonMountInterfaceBlockEntity) this.cannonMount.getYawInterface();
        yawInterface.setSpeed((float) speed);
    }





    PidController pitchPidController = new PidController();



    @LuaFunction
    public void  setPitchPid(
            double targetPitch // 目标角度
    ){
        this.pitchPidController.setKp(pidPitch.kp()).setKi(pidPitch.ki()).setKd(pidPitch.kd());
        CannonMountInterfaceBlockEntity pitchInterface = (CannonMountInterfaceBlockEntity) this.cannonMount.getPitchInterface();
        double error;
        if (selfShip!=null){
            error =Normalization.normalize_pitch(
                    targetPitch,
                    accessor.getCannonPitch(),
                    ShipEulerAngles.Pitch(selfShip),
                    true
            );
        }else{
          error = Normalization.normalize_pitch(
                  targetPitch,
                  accessor.getCannonPitch(),
                  true);
        }


        double output = this.pitchPidController.process(error);
        double maxSpeed = 256;
        output = Math.max(-maxSpeed, Math.min(maxSpeed, output));
        double tolerance = 0.5;

        if (Math.abs(error) < tolerance) {
            // 到达目标，停止旋转并重置积分
            System.out.println("pitch reach target");
            pitchInterface.setSpeed(0);
            this.pitchPidController.setIntegral(0);
        } else {

            // 使用合适的比例系数，而不是10
            pitchInterface.setSpeed((float) output);
        }

    }

    PidController yawPidController = new PidController();

    @LuaFunction
    public void setYawPid(
            double targetYaw // 目标角度

    ){

//        upDatePos();
        this.yawPidController.
                setKp(pidYaw.kp()).
                setKi(pidYaw.ki()).
                setKd(pidYaw.kd());

        CannonMountInterfaceBlockEntity yawInterface = (CannonMountInterfaceBlockEntity) this.cannonMount.getYawInterface();

        double error ;
        if(selfShip!=null){
            error = Normalization.normalize_yaw(
                    targetYaw,
                    accessor.getCannonYaw(),
                    ShipEulerAngles.Yaw(selfShip),
                    false
            );
        }
        else{
            error = Normalization.normalize_yaw(
                    targetYaw,
                    accessor.getCannonYaw(),
                    false);
        }


        double tolerance = 0.5;

        // 计算总输出

        double output = this.yawPidController.process(error);

        double maxSpeed = 256.0; // 最大速度
        output = Math.max(Math.min(output, maxSpeed), -maxSpeed);


        if (Math.abs(error) < tolerance) {
            // 到达目标，停止旋转并重置积分
            System.out.println("yaw reach target");
            yawInterface.setSpeed(0);
            this.yawPidController.setIntegral(0);
        } else {

            yawInterface.setSpeed((float) output);
        }
    }

    @Override
    public @NonNull String getType() {
        return "cannonMount";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof CannonMountPeripheral o && cannonMount == o.cannonMount;
    }
}
