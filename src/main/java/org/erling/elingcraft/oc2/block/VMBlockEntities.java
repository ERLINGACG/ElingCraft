package org.erling.elingcraft.oc2.block;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.erling.elingcraft.gmissile.block.GMissileBlock;
import org.erling.elingcraft.gmissile.block.GMissileBlockEntity;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.BLOCK_ENTITIES;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class VMBlockEntities {
    public static final RegistryObject<BlockEntityType<VMBlockEntity>> VM_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("vm_block_entity",
                    () -> BlockEntityType.Builder.of(VMBlockEntity::new,
                            VMBlock.VM_BLOCK.get()).build(null));

}
