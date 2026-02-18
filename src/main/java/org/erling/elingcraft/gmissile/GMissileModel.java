package org.erling.elingcraft.gmissile;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

import static org.erling.elingcraft.ELingCraft.MODID;

public class GMissileModel extends GeoModel<GMissileEntity> {
    @Override
    public ResourceLocation getModelResource(GMissileEntity animatable) {
        return new ResourceLocation(MODID, "geo/test_missile_ar_26710.geo.json");
    }
    @Override
    public ResourceLocation getAnimationResource(GMissileEntity animatable) {
        return new ResourceLocation(MODID, "animations/test_missile_ar_26710.animation.json");
    }

    @Override
    public ResourceLocation getTextureResource(GMissileEntity animatable) {
        return new ResourceLocation(MODID, "textures/entity/test_missile_ar_26710.png");
    }
}
