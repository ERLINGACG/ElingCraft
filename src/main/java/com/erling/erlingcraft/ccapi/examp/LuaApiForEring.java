package com.erling.erlingcraft.ccapi.examp;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dev.ryanhcode.sable.Sable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;


public class LuaApiForEring implements ILuaAPI {


    public  IComputerSystem computerSystem;

    public LuaApiForEring(Supplier<IComputerSystem> computerSystemSupplier){
        this.computerSystem = computerSystemSupplier.get();
    }

    @Override
    public String @NotNull [] getNames() {
        return new String[]{"erling_scan_exam"};
    }

    @LuaFunction
    public void testFunction(){
        var helper = Sable.HELPER;

        var subLevel = helper.getContaining(this.computerSystem.getLevel().getBlockEntity(this.computerSystem.getPosition()));
        if(subLevel == null){
            System.out.println("subLevel is null");
        }else{
            System.out.println("subLevel is not null");
        }
    }

    public Map<String, Object> pushEntity(Entity entity){
        var map = new HashMap<String, Object>();
        map.put("uuid", entity.getStringUUID());
        map.put("name", entity.getName().toString());
        map.put("x", entity.getX());
        map.put("y", entity.getY());
        map.put("z", entity.getZ());
        map.put("type", entity.getType().toString());

        var aabbList = new ArrayList<Double>();
        aabbList.add(entity.getBoundingBox().maxX);
        aabbList.add(entity.getBoundingBox().maxY);
        aabbList.add(entity.getBoundingBox().maxZ);
        aabbList.add(entity.getBoundingBox().minX);
        aabbList.add(entity.getBoundingBox().minY);
        aabbList.add(entity.getBoundingBox().minZ);
        map.put("AABB", aabbList);

        map.put("xRot", entity.getXRot());
        map.put("yRot", entity.getYRot());
        return map;
    }

    @LuaFunction
    public Map<String, Double> getThisPos() {
        var subLevel = GetClassInfoKt.getCurrentSubLevel(computerSystem);
        if(subLevel == null){
            return Map.of(
                    "x", (double) this.computerSystem.getPosition().getX(),
                    "y", (double) this.computerSystem.getPosition().getY(),
                    "z", (double) this.computerSystem.getPosition().getZ()
            );
        }
        var pos = GetClassInfoKt.getPos(subLevel);
        return Map.of(
                "x", pos[0],
                "y", pos[1],
                "z", pos[2]
        );
    }

    @LuaFunction
    public List<Map<String, Object>> scanForDistance(double radius,double maxDist) {

        var pos = getThisPos();
        double x= pos.get("x");
        double y= pos.get("y");
        double z= pos.get("z");
        AABB aabb = new AABB(x - radius, y - radius, z - radius,
                x + radius, y + radius, z + radius);
        final double[] MAX_DISTANCE = {maxDist};
        var entities = this.computerSystem.getLevel().getEntities(null, aabb);
        var entityMap = new ArrayList<Map<String, Object>>();
        entities.forEach(
                entity -> {
                    if (entity.getType() == net.minecraft.world.entity.EntityType.ITEM) {
                        return;
                    }
                    double distance = Math.sqrt(
                            Math.pow(entity.getX() - x, 2) +
                                    Math.pow(entity.getY() - y, 2) +
                                    Math.pow(entity.getZ() - z, 2)
                    );

                    var map = pushEntity(entity);
                    if(distance < MAX_DISTANCE[0]){
                        entityMap.add(map);
                        MAX_DISTANCE[0] = distance;
                    }

                }
        );
        return entityMap;
    }


    @LuaFunction
    public List<Map<String, Object>> scanForEntities(double radius) {

        var pos = getThisPos();
        double x= pos.get("x");
        double y= pos.get("y");
        double z= pos.get("z");
        AABB aabb = new AABB(x - radius, y - radius, z - radius,
                             x + radius, y + radius, z + radius);

        var entities = this.computerSystem.getLevel().getEntities(null, aabb);
        var entityMap = new ArrayList<Map<String, Object>>();
        entities.forEach(
                entity -> {
                     if (entity.getType() == net.minecraft.world.entity.EntityType.ITEM) {
                        return;
                     }
                     entityMap.add(pushEntity(entity));
                }
        );
        return entityMap;
    }

    @LuaFunction
    public Map<String, Double> getThisAngles() throws LuaException {
        var subLevel = GetClassInfoKt.getCurrentSubLevel(computerSystem);
        if(subLevel == null){
            throw new LuaException("No ship on this sub-level");
        }
        var angList = GetClassInfoKt.getSubLevelInfo(subLevel);
        return Map.of(
                "roll", angList[0],
                "pitch", angList[1],
                "yaw", angList[2]
        );
    }
}
