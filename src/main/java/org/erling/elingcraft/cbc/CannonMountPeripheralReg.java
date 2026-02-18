package org.erling.elingcraft.cbc;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.erling.elingcraft.ELingCraft;
import org.erling.elingcraft.test.cbc.CbcPeripheral;
import org.erling.elingcraft.utils.per.PeripheralProvider;
import rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity;

@Mod.EventBusSubscriber(modid = ELingCraft.MODID)
public class CannonMountPeripheralReg {

    @SubscribeEvent
    public static void attachPeripherals(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof CannonMountBlockEntity cbc) {
            PeripheralProvider.attach(event, cbc, CannonMountPeripheral::new);
        }
    }
}
