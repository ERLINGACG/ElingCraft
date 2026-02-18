package org.erling.elingcraft.gmissile;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.erling.elingcraft.alg.cbc.NearestDistancePriority;
import org.jspecify.annotations.NonNull;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.effects.particles.smoke.TrailSmokeParticleData;
import rbasamoyai.createbigcannons.index.CBCEntityTypes;
import rbasamoyai.createbigcannons.munitions.ShellExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import static org.erling.elingcraft.gmissile.GMissileSounds.MISSILE_FLY;

public class GMissileEntity extends Projectile implements GeoEntity {


    double init_X_speed = 0;
    double init_Y_speed = 0;
    double init_Z_speed = 0;

    public GMissileEntity setInit_Z_speed_Max(double init_Z_speed_Max) {
        this.init_Z_speed_Max = init_Z_speed_Max;
        return this;
    }

    public GMissileEntity setInit_Y_speed_Max(double init_Y_speed_Max) {
        this.init_Y_speed_Max = init_Y_speed_Max;
        return this;
    }

    public GMissileEntity setInit_X_speed_Max(double init_X_speed_Max) {
        this.init_X_speed_Max = init_X_speed_Max;
        return this;
    }

    double init_X_speed_Max = 0;
    double init_Y_speed_Max = 0;
    double init_Z_speed_Max = 0;

    protected static final RawAnimation FLY_ANIM = RawAnimation.begin().thenLoop("animation");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    public GMissileEntity(EntityType<? extends GMissileEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "Flying", 5, this::flyAnimController));
    }

    protected <E extends GMissileEntity> PlayState flyAnimController(final AnimationState<E> event) {
        if (event.isMoving())
            return event.setAndContinue(FLY_ANIM);

        return PlayState.STOP;
    }


    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    @Override
    protected void defineSynchedData() {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag p_20052_) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag p_20139_) {

    }


    private void Boom(){
        var explosion = new ShellExplosion(
                this.level(),          // 1. 炮弹所在的世界
                this,                  // 2. 爆炸来源：当前的高爆炮弹实体
                null,
                this.getX(),           // 4. 爆炸中心X坐标
                this.getY(),           // 5. 爆炸中心Y坐标
                this.getZ(),           // 6. 爆炸中心Z坐标
                10.0F,                  // 7. 爆炸半径，标准高爆弹5格范围
                true,                  // 8. 爆炸引燃周围方块
                Level.ExplosionInteraction.TNT // 9. TNT式爆炸交互规则
        );
//                            explosion.explode();
        CreateBigCannons.handleCustomExplosion(this.level(), explosion);
        Vec3 velocity = this.getDeltaMovement();
        CBCProjectileBurst.spawnConeBurst(
                level(),
                CBCEntityTypes.SHRAPNEL_BURST.get(),
                new Vec3(this.getX(), this.getY(), this.getZ()),
                velocity,
                10, // 爆发弹丸数量
                0.5 // 扩散参数
        );
    }

    public boolean simpleRaycastCheck() {
        if (this.level().isClientSide || !this.isAlive()) {
            return false;
        }

        // 获取当前位置和方向
        Vec3 startPos = this.position();
        Vec3 motion = this.getDeltaMovement();

        // 如果没在移动，不检测
        if (motion.lengthSqr() < 0.01) {
            return false;
        }

        // 计算前方2格的位置
        Vec3 direction = motion.normalize();
        Vec3 endPos = startPos.add(direction.scale(2.0));

        // 创建ClipContext
        ClipContext context = new ClipContext(
                startPos,
                endPos,
                ClipContext.Block.COLLIDER,  // 检测会碰撞的方块
                ClipContext.Fluid.NONE,      // 不检测液体
                this                         // 上下文
        );

        // 发射射线
        BlockHitResult hit = this.level().clip(context);

        // 检查是否命中
        if (hit.getType() != HitResult.Type.MISS) {
            return true; // 命中方块
        }

        // 可选：检查实体碰撞
        AABB checkBox = new AABB(
                Math.min(startPos.x, endPos.x) - 0.5,
                Math.min(startPos.y, endPos.y) - 0.5,
                Math.min(startPos.z, endPos.z) - 0.5,
                Math.max(startPos.x, endPos.x) + 0.5,
                Math.max(startPos.y, endPos.y) + 0.5,
                Math.max(startPos.z, endPos.z) + 0.5
        );

        List<Entity> entities = this.level().getEntities(
                this,
                checkBox,
                entity -> entity != this && entity.isPickable() && !(entity instanceof Player)
        );

        return !entities.isEmpty(); // 如果有实体，返回true
    }



    private String lockUUID="";

    @FunctionalInterface
    interface MyRunnable {
        void run();
    }


    @Override
    public void tick(){

        super.tick();
        if (simpleRaycastCheck()){
            Boom();
            this.discard();
        }

        var add_speed_task = (MyRunnable) () -> {

              double add_speed=0.1;
//            if(this.tickCount<=100){
                if(Math.abs(this.init_X_speed)<=Math.abs(this.init_X_speed_Max)){
                    if(this.init_X_speed_Max<0){
                        this.init_X_speed-=add_speed;
                    }else{
                        this.init_X_speed+=add_speed;
                    }
                }
                if(Math.abs(this.init_Y_speed)<=Math.abs(this.init_Y_speed_Max)){
                    if(this.init_Y_speed_Max<0){
                        this.init_Y_speed-=add_speed;
                    }else{
                        this.init_Y_speed+=add_speed;
                    }
                }
                if(Math.abs(this.init_Z_speed)<=Math.abs(this.init_Z_speed_Max)){
                    if(this.init_Z_speed_Max<0){
                        this.init_Z_speed-=add_speed;
                    }else{
                        this.init_Z_speed+=add_speed;
                    }
                }
                System.out.println("add speed "+this.init_X_speed+","+this.init_Y_speed+","+this.init_Z_speed);
                setDeltaMovement(this.init_X_speed,this.init_Y_speed,this.init_Z_speed);
//            }
        };
//        if(this.tickCount<=100){
//            add_speed_task.run();
//            return;
//        }


        this.move(MoverType.SELF, this.getDeltaMovement());
        int trailLifetime = 280; // 推荐：短尾迹，不卡顿，效果适中；想变长尾迹改成 280 + level.random.nextInt(50)
        ParticleOptions smokeParticle = new TrailSmokeParticleData(trailLifetime); // 原版烟雾粒子
        if (level().isClientSide) { // 只在客户端生成粒子，服务端跳过
            // 原版循环次数：10次 → 生成10个插值粒子，形成连贯的尾迹线（源码原版数值）
            for (int i = 0; i < 10; ++i) {
                double partial = i * 0.1F;
                // 原版线性插值：计算【上一帧坐标】到【当前坐标】的粒子点位 → 连贯尾迹核心
                double dx = Mth.lerp(partial, this.xo, this.getX());
                double dy = Mth.lerp(partial, this.yo, this.getY());
                double dz = Mth.lerp(partial, this.zo, this.getZ());
                // 原版随机偏移量：粒子微小抖动，尾迹更自然，不僵硬（源码原版数值）
                double sx = level().random.nextDouble() * 0.004D - 0.002D;
                double sy = level().random.nextDouble() * 0.004D - 0.002D;
                double sz = level().random.nextDouble() * 0.004D - 0.002D;
                // 原版粒子生成方法：addAlwaysVisibleParticle → 穿透方块可见，永不遮挡（核心区别！）
                level().addAlwaysVisibleParticle(smokeParticle, true, dx, dy, dz, sx, sy, sz);
            }
        }
        AABB aabb = new AABB(
                this.getX() - 100,
                this.getY() - 100,
                this.getZ() - 100,
                this.getX() + 100,
                this.getY() + 100,
                this.getZ() + 100
        );
        List<Player> players = this.level().getEntitiesOfClass(Player.class, aabb);

        for(var player : players){
//            System.out.println("sounds missile");
            if (this.tickCount %10 ==0){
            this.level().playSound(
                    player,
                    this.getX(), this.getY(), this.getZ(),
                    MISSILE_FLY.get(),  // 调用你的artyfall飞行音效！
                    SoundSource.NEUTRAL,
                    3.5F,            // 飞行音效音量适中，氛围感拉满
                    1.0F
            );}
        }
        Predicate<Entity> condition = entity -> entity instanceof Phantom;
        List<Entity> entities = level().getEntities((Entity)null,aabb,condition);
        if(Objects.equals(this.lockUUID, "") && !entities.isEmpty()){
            this.lockUUID = entities.get(NearestDistancePriority.findNearestIndex(
                    entities,
                    (int)this.getX(),
                    (int)this.getY(),
                    (int)this.getZ()
            )).getUUID().toString();
        }
            if (!this.level().isClientSide) {
                if(entities.isEmpty() || Objects.equals(this.lockUUID, "")){
//                    this.setDeltaMovement(0,0,-0.5);
                }
                for(Entity entity : entities){


                    if(entity.getUUID().toString().equals(this.lockUUID)){

                        if(!entity.isAlive()){
                            this.lockUUID="";
                            continue;
                        }
                        double dx = entity.getX() - this.getX();
                        double dy = entity.getY() - this.getY();
                        double dz = entity.getZ() - this.getZ();

                        // 计算距离
                        double distance = Math.sqrt(dx*dx + dy*dy + dz*dz);

                        double speed = 1.5;

                        this.setDeltaMovement(
                                dx/distance * speed,
                                dy/distance * speed,
                                dz/distance * speed);

                        if (distance <= 6 || simpleRaycastCheck()){

                            Boom();
                            this.discard();
                        }
                    }

                }

            }
    }

}
