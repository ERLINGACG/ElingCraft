package org.erling.elingcraft.test.vs;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.valkyrienskies.core.api.ships.QueryableShipData;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

public class Test1 {

    public static void getINFO(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        final double SEARCH_RANGE = 20.0D; // 20格范围
        Vec3 playerPos = player.position(); // 获取玩家当前坐标

        System.out.println("Test1 getINFO");
        QueryableShipData<Ship> qsd = VSGameUtilsKt.getAllShips(player.level());
        qsd.forEach(ship -> {
            double x = ship.getTransform().getPositionInWorld().x();
            double y = ship.getTransform().getPositionInWorld().y();
            double z = ship.getTransform().getPositionInWorld().z();
            // 核心修改：保留1位小数（四舍五入）
            double x1 = Math.round(x * 10) / 10.0;
            double y1 = Math.round(y * 10) / 10.0;
            double z1 = Math.round(z * 10) / 10.0;
            // 打印
            System.out.println("Ship ID: " + ship.getId() + " | X: " + x1 + " Y: " + y1 + " Z: " + z1);
        });
    }

}
