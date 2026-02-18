package org.erling.elingcraft.utils.per;

import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import org.erling.elingcraft.ELingCraft;

public class PeripheralUtils {
    public static final Capability<IPeripheral> CAPABILITY_PERIPHERAL =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static final ResourceLocation PERIPHERAL =
            new ResourceLocation(ELingCraft.MODID, "peripheral");

}
