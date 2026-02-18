package org.erling.elingcraft.gmissile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GMissileRenderer extends GeoEntityRenderer<GMissileEntity> {

    public GMissileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GMissileModel());
    }

    @Override
    public void render(GMissileEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        // 获取速度向量
        Vec3 velocity = entity.getDeltaMovement();

        // 如果速度不为零，计算基于速度的旋转角度
        if (velocity.length() > 0.001) {
            // 计算俯仰角 (pitch) - 基于Y轴速度分量
            // Math.atan2(y, horizontalDistance) 返回弧度，转换为角度
            // 注意：Minecraft中正俯仰角表示向下看，所以取负值
            double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            float pitch = (float) Math.toDegrees(Math.atan2(-velocity.y, horizontalSpeed));

            // 计算偏航角 (yaw) - 基于X和Z轴速度分量
            // Math.atan2(z, x) 返回弧度，转换为角度
            // Minecraft中0度指向正南，90度指向正西，需要调整
            float yaw = (float) Math.toDegrees(Math.atan2(velocity.z, velocity.x));
            yaw = 90.0F - yaw; // 调整角度系统

//            System.out.println("基于速度的旋转 - Yaw: " + yaw + ", Pitch: " + pitch);

            // 应用旋转 - 先偏航后俯仰
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));

            // 如果需要滚转角 (roll)，可以根据横向加速度或其他因素计算
            // 例如，如果导弹有制导或旋转效果
            // float roll = calculateRollBasedOnAcceleration(entity);
            // poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        } else {
            // 速度接近零时，使用实体自身的旋转
            poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        poseStack.popPose();
    }
}
