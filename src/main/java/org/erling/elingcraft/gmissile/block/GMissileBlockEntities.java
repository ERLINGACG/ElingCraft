package org.erling.elingcraft.gmissile.block;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.BLOCK_ENTITIES;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GMissileBlockEntities {
    public static final RegistryObject<BlockEntityType<GMissileBlockEntity>> G_MISSILE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("g_missile_block_entity",
                    () -> BlockEntityType.Builder.of(GMissileBlockEntity::new,
                            GMissileBlock.G_MISSILE_BLOCK.get()).build(null));
}
