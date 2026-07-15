package com.erling.erlingcraft.register.block;

import com.erling.erlingcraft.block.ProxyBlock;
import com.erling.erlingcraft.block_entity.ProxyBlockEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.erling.erlingcraft.register.IRegisterFac.*;

public class ProxyBlockRegister {

    public static final DeferredBlock<Block> PROXY_BLOCK = BLOCKS.register("proxy_block",
            () -> new ProxyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F).noOcclusion()));

    public static final DeferredItem<BlockItem> PROXY_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("proxy_block", PROXY_BLOCK);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProxyBlockEntity>> PROXY_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("proxy_block_entity",
                    () -> BlockEntityType.Builder.of(ProxyBlockEntity::new, PROXY_BLOCK.get()).build(null)
            );


    public static void register() {
    }
}
