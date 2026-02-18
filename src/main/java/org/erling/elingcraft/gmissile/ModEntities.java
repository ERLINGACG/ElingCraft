package org.erling.elingcraft.gmissile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.ENTITIES;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEntities {

    public static final RegistryObject<EntityType<GMissileEntity>> GMISSILE = ENTITIES.register("gmissile",
            () -> EntityType.Builder.of(GMissileEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f)
                    .build("gmissile"));
}
