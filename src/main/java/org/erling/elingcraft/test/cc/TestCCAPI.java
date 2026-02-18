package org.erling.elingcraft.test.cc;

import dan200.computercraft.api.lua.*;
import org.erling.elingcraft.item.ifuze.CustomTimedFuze;
import org.joml.Vector3d;
import org.jspecify.annotations.NonNull;
import org.valkyrienskies.core.api.ships.QueryableShipData;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.*;

public class TestCCAPI implements ILuaAPI {

    private final String[] names = {"test"};

    private final  IComputerSystem system;


    public TestCCAPI(IComputerSystem system) {
        this.system = system;

    }

    @Override
    public String @NonNull [] getNames() {
        return names;
    }


    @LuaFunction
    public void setTargetType(String type){
        CustomTimedFuze.targetType = type;
    }

    @LuaFunction
    public void getThisInfo(){

        Ship ship = VSGameUtilsKt.getShipManagingPos(system.getLevel(),system.getPosition());
        if (ship != null) {
//            System.out.println(ship.getTransform().getPositionInWorld());
            double x = ship.getTransform().getPositionInWorld().x();
            double y = ship.getTransform().getPositionInWorld().y();
            double z = ship.getTransform().getPositionInWorld().z();
            // 核心修改：保留1位小数（四舍五入）
            double x1 = Math.round(x * 10) / 10.0;
            double y1 = Math.round(y * 10) / 10.0;
            double z1 = Math.round(z * 10) / 10.0;

            System.out.println("Ship ID: " + ship.getId() + " | X: " + x1 + " Y: " + y1 + " Z: " + z1);
        } else{
            System.out.println(this.system.getPosition());
        }
//        System.out.println(system.getPosition());

    }



    @LuaFunction
    public void test() {
        System.out.println("test");
    }
    @LuaFunction
    public void testPrint(String str){
        System.out.println(str);
    }


    @LuaFunction
    public void testCallBack(ILuaCallback callback) throws LuaException {
        // 执行Lua回调函数【无参调用】
        System.out.println(callback.toString());
        callback.resume(null);
    }


    @LuaFunction
    public List<Map<String,Object>> scanShip(int radius){
        Ship self = VSGameUtilsKt.getShipManagingPos(system.getLevel(),system.getPosition());

        QueryableShipData<Ship> qsd = VSGameUtilsKt.getAllShips(this.system.getLevel());
        List<Map<String,Object>> result_l=new ArrayList<>();
        if(self==null){
            qsd.forEach(ship -> {
                addShipData_for_land(ship,result_l,radius);
            });
            return result_l;
        }else {
            qsd.forEach(ship -> {
                if (self.getId()!=ship.getId()) {
                    addShipData_for_ship(ship,self,result_l,radius);
                }
            });
            return result_l;
        }

    }
    // 🔥 抽取公共方法，彻底消除重复代码
//    private void addShipData(Ship ship, List<Map<String, Object>> list) {
//        var shipPos = ship.getTransform().getPositionInWorld();
//        double x = Math.round(shipPos.x() * 10) / 10.0;
//        double y = Math.round(shipPos.y() * 10) / 10.0;
//        double z = Math.round(shipPos.z() * 10) / 10.0;
//
//        Map<String, Object> shipDataMap = new HashMap<>();
//        shipDataMap.put("id", ship.getId());
//        shipDataMap.put("x", x);
//        shipDataMap.put("y", y);
//        shipDataMap.put("z", z);
//        shipDataMap.put("name", ship.getSlug() == null ? "" : ship.getSlug());
//        shipDataMap.put("dimension", ship.getChunkClaimDimension());
//
//        list.add(shipDataMap);
//    }

    public void addShipData_for_land(Ship ship,List<Map<String, Object>> list,int radius) {
        var shipPos = ship.getTransform().getPositionInWorld();
        var selfPos = system.getPosition();
        double x = Math.round(shipPos.x() * 10) / 10.0;
        double y = Math.round(shipPos.y() * 10) / 10.0;
        double z = Math.round(shipPos.z() * 10) / 10.0;

        double selfX = selfPos.getX();
        double selfY = selfPos.getY();
        double selfZ = selfPos.getZ();
        double dx = x-selfX;
        double dy = y-selfY;
        double dz = z-selfZ;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance <= radius) {
            var transform = ship.getTransform();
            var rotation = transform.getRotation();
            Vector3d eulerRad = new Vector3d();
            rotation.getEulerAnglesXYZ(eulerRad);
            double roll = Math.round(eulerRad.x() * 10) / 10.0;
            double pitch = Math.round(eulerRad.y() * 10) / 10.0;
            double yaw = Math.round(eulerRad.z() * 10) / 10.0;
            double pitchDeg = Math.toDegrees(pitch); // 俯仰角度
            double yawDeg = Math.toDegrees(yaw);     // 偏航角度【核心，飞船的左右朝向】
            double rollDeg = Math.toDegrees(roll);   // 翻滚角度

            Map<String, Object> shipDataMap = new HashMap<>();
            shipDataMap.put("id", ship.getId());
            shipDataMap.put("x", x);

            shipDataMap.put("y", y);
            shipDataMap.put("z", z);
            shipDataMap.put("name", ship.getSlug() == null ? "" : ship.getSlug());
            shipDataMap.put("dimension", ship.getChunkClaimDimension());
            shipDataMap.put("distance", distance);
            shipDataMap.put("roll", roll);
            shipDataMap.put("pitch", pitch);
            shipDataMap.put("yaw", yaw);
            shipDataMap.put("rollDeg", rollDeg);
            shipDataMap.put("pitchDeg", pitchDeg);
            shipDataMap.put("yawDeg", yawDeg);
            list.add(shipDataMap);
        }

    }

    public void addShipData_for_ship(Ship ship,Ship self, List<Map<String, Object>> list,int radius) {
        var shipPos = ship.getTransform().getPositionInWorld();
        var selfPos = self.getTransform().getPositionInWorld();
        double x = Math.round(shipPos.x() * 10) / 10.0;
        double y = Math.round(shipPos.y() * 10) / 10.0;
        double z = Math.round(shipPos.z() * 10) / 10.0;

        double selfX = Math.round(selfPos.x() * 10) / 10.0;
        double selfY = Math.round(selfPos.y() * 10) / 10.0;
        double selfZ = Math.round(selfPos.z() * 10) / 10.0;
        double dx = x-selfX;
        double dy = y-selfY;
        double dz = z-selfZ;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);


        if (distance <= radius) {
            var transform = ship.getTransform();
            var rotation = transform.getRotation();
            Vector3d eulerRad = new Vector3d();
            rotation.getEulerAnglesXYZ(eulerRad);
            double roll = Math.round(eulerRad.x() * 10) / 10.0;
            double pitch = Math.round(eulerRad.y() * 10) / 10.0;
            double yaw = Math.round(eulerRad.z() * 10) / 10.0;
            double pitchDeg = Math.toDegrees(pitch); // 俯仰角度
            double yawDeg = Math.toDegrees(yaw);     // 偏航角度【核心，飞船的左右朝向】
            double rollDeg = Math.toDegrees(roll);   // 翻滚角度

            Map<String, Object> shipDataMap = new HashMap<>();
            shipDataMap.put("id", ship.getId());
            shipDataMap.put("x", x);
            shipDataMap.put("y", y);
            shipDataMap.put("z", z);
            shipDataMap.put("name", ship.getSlug() == null ? "" : ship.getSlug());
            shipDataMap.put("dimension", ship.getChunkClaimDimension());
            shipDataMap.put("distance", distance);
            shipDataMap.put("roll", roll);
            shipDataMap.put("pitch", pitch);
            shipDataMap.put("yaw", yaw);
            shipDataMap.put("rollDeg", rollDeg);
            shipDataMap.put("pitchDeg", pitchDeg);
            shipDataMap.put("yawDeg", yawDeg);
            list.add(shipDataMap);
        }

    }


}
