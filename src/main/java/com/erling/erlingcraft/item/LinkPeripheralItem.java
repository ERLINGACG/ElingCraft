package com.erling.erlingcraft.item;


import com.erling.erlingcraft.block_entity.ProxyBlockEntity;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Objects;

public class LinkPeripheralItem extends Item {

    private static final String PROXY_POS_KEY = "proxy_pos";
    private ProxyBlockEntity proxyBlockEntity;
    public LinkPeripheralItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {


        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos clickedPos = context.getClickedPos();
        BlockEntity blockEntity = level.getBlockEntity(clickedPos);


        IPeripheral peripheral = level.getCapability(
                PeripheralCapability.get(),
                clickedPos,
                null
        );
        if(blockEntity instanceof ProxyBlockEntity _proxyBlockEntity) {
            this.proxyBlockEntity = _proxyBlockEntity;
            if (!level.isClientSide && player != null) {
                player.sendSystemMessage(
                        Component.literal("set proxy pos to "+ clickedPos)
                );
            }
            return InteractionResult.SUCCESS;
        }

        if(peripheral != null && proxyBlockEntity != null && !level.isClientSide) {
            proxyBlockEntity.setPeripheral(
                    peripheral.getType()+"_"+proxyBlockEntity.getIndex(),
                          peripheral, clickedPos
            );
            proxyBlockEntity.setIndex(proxyBlockEntity.getIndex()+1);
            if (player != null) {
                player.sendSystemMessage(
                        Component.literal("link peripheral "+ peripheral.getType()+" to proxy "+ clickedPos)
                );
            }
        }else{
            if (player != null && (!level.isClientSide || peripheral == null)) {
                player.sendSystemMessage(
                        Component.literal("proxy is failed")
                );
            }
        }
        return InteractionResult.SUCCESS;
    }


}
