package org.erling.elingcraft.gmissile.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nullable;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.BLOCKS;
import static org.erling.elingcraft.data.res.DeferredResource.ITEMS;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GMissileBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;


    public GMissileBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    // 添加状态定义方法
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GMissileBlockEntity(pos, state);
    }

    @Override
    public @NonNull RenderShape getRenderShape(@NonNull BlockState state) {
        // 使用实体渲染，这样 GeckoLib 才能渲染模型
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // 获取玩家面朝的方向（水平方向）
        Direction direction = context.getHorizontalDirection();
        return this.defaultBlockState().setValue(FACING, direction.getOpposite());

    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NonNull Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        // 使用 createTickerHelper 的简写形式
        return createTickerHelper(blockEntityType,
                GMissileBlockEntities.G_MISSILE_BLOCK_ENTITY.get(),
                GMissileBlockEntity::tick); // 如果 tick 方法签名匹配，可以直接使用方法引用
    }


    public static final RegistryObject<Block> G_MISSILE_BLOCK = BLOCKS.register("g_missile_block",
            () -> new GMissileBlock(BlockBehaviour.Properties.of()
                    .noOcclusion()
                    .lightLevel(state -> 0)
//                    .mapColor(MapColor.METAL)  // 材质颜色
                    .strength(5.0f, 6.0f)      // 硬度和爆炸抗性
                    .requiresCorrectToolForDrops() // 需要正确的工具采集
                    .sound(net.minecraft.world.level.block.SoundType.METAL))); // 声音

    public static final RegistryObject<Item> G_MISSILE_BLOCK_ITEM = ITEMS.register("g_missile_block",
            () -> new BlockItem(G_MISSILE_BLOCK.get(),
                    new Item.Properties() // 可以在这里设置物品属性
            ));


}
