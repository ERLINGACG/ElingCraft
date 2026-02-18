package org.erling.elingcraft.alg.cbc;

import net.minecraft.world.entity.Entity;

import java.util.*;

// 最近距离优先
public class NearestDistancePriority {


    public static int findNearestIndex(List<?> entityList,int x,int y,int z) {

        double nearestDistance = Double.MAX_VALUE;
        int index=0;
        for(int i=0;i<entityList.size();i++){

            Entity entity = (Entity) entityList.get(i);
            double distance = entity.distanceToSqr(x, y, z);

            if (distance < nearestDistance) {
                nearestDistance = distance;
                index=i;
            }

        }
        return index;
    }

    public static Entity findNearestEntity(List<?> entityList,int x,int y,int z) {

        int index = findNearestIndex(entityList, x, y, z);
        return (Entity) entityList.get(index);
    }




}
