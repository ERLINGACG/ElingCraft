package org.erling.elingcraft.gmissile.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.common.Mod;
import org.erling.elingcraft.gmissile.GMissileEntity;
import org.erling.elingcraft.gmissile.ModEntities;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.util.RenderUtils;

import static net.minecraft.core.Direction.SOUTH;

public class GMissileBlockEntity extends BlockEntity implements GeoBlockEntity {




    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GMissileBlockEntity(BlockPos pos, BlockState state) {
        super(GMissileBlockEntities.G_MISSILE_BLOCK_ENTITY.get(), pos, state);


    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private PlayState predicate(AnimationState<GMissileBlockEntity> animationState) {
        // 如果有动画，在这里定义动画逻辑
        // 对于静态方块，通常返回 PlayState.STOP
        return PlayState.STOP;
    }


    @FunctionalInterface
    interface Task_run {
        void run();
    }



    public static void tick(Level level, BlockPos pos, BlockState state, GMissileBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return; // 客户端不处理红石逻辑
        }

        Ship ship = VSGameUtilsKt.getShipManagingPos(level, pos);
        double X= pos.getX();
        double Y= pos.getY();
        double Z= pos.getZ();
        if(ship!=null){
            var spawnPos= ship.getTransform().getPositionInWorld();
            X=(double)Math.round(spawnPos.x() * 10)/10;
            Y=(double)Math.round(spawnPos.y() * 10)/10;;
            Z=(double)Math.round(spawnPos.z() * 10)/10;
        }


        boolean isReceivingSignal = level.hasNeighborSignal(pos);

        if (isReceivingSignal) {
            // 执行红石激活时的逻辑

            System.out.println("红石信号激活！位置：" + pos);

            level.scheduleTick(pos, state.getBlock(), 0); // 延迟20ticks（1秒）
            level.removeBlock(pos,false);


            GMissileEntity missile = new GMissileEntity(
                    ModEntities.GMISSILE.get(),
                    level
            );
//            missile.setPos(
//                X+0.5,
//                    Y+0.5,
//                    Z+0.5
//            );
              missile.setPos(pos.getX(),pos.getY(),pos.getZ());
//            missile.setDeltaMovement(0,0.2,0.3);

            if (state.hasProperty(GMissileBlock.FACING)) {
                Direction facing = state.getValue(GMissileBlock.FACING);

                // 根据朝向设置速度向量
                switch (facing) {
                    case NORTH: // 朝北，Z轴负方向

                        missile.setDeltaMovement(0, 0, -0.3);
                        System.out.println("set E");
                        break;
                    case SOUTH: // 朝南，Z轴正方向
                        missile.setDeltaMovement(0, 0, 0.3);
                        System.out.println("set S");
                        break;
                    case WEST: // 朝西，X轴负方向
                        missile.setDeltaMovement(-0.3, 0, 0);
                        System.out.println("set W");
                        break;
                    case EAST: // 朝东，X轴正方向
                        missile.setDeltaMovement(0.3, 0, 0);
                        System.out.println("set E");
                        break;
                    case UP: // 朝上，Y轴正方向
                        missile.setDeltaMovement(0, 0.3, 0);
                        System.out.println("set U");
                        break;
                    case DOWN: // 朝下，Y轴负方向
                        missile.setDeltaMovement(0, -0.3, 0);
                        System.out.println("set D");
                        break;
                    default:
                        missile.setDeltaMovement(0, 0.2, 0.3); // 默认朝向
                        System.out.println("set Default");
                }
            } else {
                // 如果方块没有朝向属性，使用默认速度
                missile.setDeltaMovement(0, 0.2, 0.3);
                        System.out.println("no Default");
            }

            level.addFreshEntity(missile);
//            System.out.println("set to x:" + X + " y:" + Y + " z:" + Z);
            System.out.println("发射");
        }
    }



    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    // 重写这个方法以获取正确的渲染位置
    @Override
    public double getTick(Object blockEntity) {
        return RenderUtils.getCurrentTick();
    }
}
