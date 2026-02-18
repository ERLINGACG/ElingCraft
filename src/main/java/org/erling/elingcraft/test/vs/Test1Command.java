package org.erling.elingcraft.test.vs;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.erling.elingcraft.ELingCraft;

@Mod.EventBusSubscriber(modid = ELingCraft.MODID)
public class Test1Command {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        // 注册指令 /printship
        dispatcher.register(Commands.literal("printship")
                .requires(source -> source.hasPermission(2)) // 需要管理员权限
                .executes(context -> {
                    // 调用工具类打印信息
                    Test1.getINFO(context.getSource().getPlayerOrException());
                    return 1;
                })
        );
    }
}
