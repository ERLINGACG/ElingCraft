package org.erling.elingcraft.gmissile.block;

import net.minecraft.resources.ResourceLocation;
import org.erling.elingcraft.gmissile.GMissileEntity;
import software.bernie.geckolib.model.GeoModel;

import static org.erling.elingcraft.ELingCraft.MODID;

public class GMissileBlockModel extends GeoModel<GMissileBlockEntity> {

    @Override
    public ResourceLocation getModelResource(GMissileBlockEntity gMissileBlockEntity) {
         return new ResourceLocation(MODID, "geo/test_missile_ar_26710.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GMissileBlockEntity gMissileBlockEntity) {
        return new ResourceLocation(MODID, "textures/entity/test_missile_ar_26710.png");

    }

    @Override
    public ResourceLocation getAnimationResource(GMissileBlockEntity gMissileBlockEntity) {
        return null;
    }
}
