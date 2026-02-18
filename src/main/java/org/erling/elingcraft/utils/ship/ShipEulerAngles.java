package org.erling.elingcraft.utils.ship;

import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.Ship;

public class ShipEulerAngles {

    public static double Pitch(Ship ship) {
        var shipRotation = ship.getTransform().getRotation();

        // 计算船舶的前向向量（局部坐标系Z轴正方向）
        Vector3d forward = new Vector3d(0, 0, 1);
        shipRotation.transform(forward);

        // 计算船舶的上向量（局部坐标系Y轴正方向）
        Vector3d up = new Vector3d(0, 1, 0);
        shipRotation.transform(up);

        // 计算俯仰角：前向向量与水平面(XZ平面)的夹角
        double horizontalLength = Math.sqrt(forward.x() * forward.x() + forward.z() * forward.z());

        return Math.toDegrees(Math.atan2(forward.y(), horizontalLength));
    }

    public static double Yaw(Ship ship) {
        var shipRotation = ship.getTransform().getRotation();
        // 计算船舶的前向向量
        Vector3d forward = new Vector3d(0, 0, 1); // 局部坐标系前向
        shipRotation.transform(forward); // 转换为世界坐标系
        // 从世界坐标系前向向量计算偏航角
        return Math.toDegrees(Math.atan2(forward.x(), forward.z()));
    }
}
