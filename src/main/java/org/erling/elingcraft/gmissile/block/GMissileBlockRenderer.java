package org.erling.elingcraft.gmissile.block;


import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.jspecify.annotations.NonNull;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class GMissileBlockRenderer extends GeoBlockRenderer<GMissileBlockEntity> {

    public GMissileBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(new GMissileBlockModel());
//        this.geoRenderer = new GeoRenderer<>(new GMissileBlockModel());
    }


    // 委托给一个GeoRenderer实例
//    private final GeoRenderer<GMissileBlockEntity> geoRenderer;
//    private final GeoModel<GMissileBlockEntity> model;

    @Override
    public RenderType getRenderType(GMissileBlockEntity animatable,
                                    ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource,
                                    float partialTick) {
        // 使用实体渲染类型而不是方块渲染类型
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }


//
//    @Override
//    public void render(@NonNull GMissileBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
//        // 你的代码
//    }



}