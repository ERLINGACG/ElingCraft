package org.erling.elingcraft.oc2.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.jspecify.annotations.Nullable;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.BLOCKS;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class VMBlock extends BaseEntityBlock {
    public VMBlock() {
        super(Properties.of()
                .mapColor(MapColor.METAL)  // 材质颜色
                .strength(5.0f, 6.0f)      // 硬度和爆炸抗性
                .requiresCorrectToolForDrops() // 需要正确的工具采集
                .sound(SoundType.METAL)    // 金属声音
//                .noOcclusion()             // 允许看到后面的方块（如果需要透明效果）
                .lightLevel(state -> 0));  // 发光等级
    }


    // 注册方块
    public static final RegistryObject<Block> VM_BLOCK = BLOCKS.register("vm_block", VMBlock::new);

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VMBlockEntity(pos,state);
    }


    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            // 获取方块实体并调用 onRightClick
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof VMBlockEntity vmBe) {
//                vmBe.onRightClick(level);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
