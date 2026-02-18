package org.erling.elingcraft.utils.per;

import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.erling.elingcraft.test.cbc.TetsCBCAPI;

import javax.annotation.Nullable;
import java.util.function.Function;

import static org.erling.elingcraft.utils.per.PeripheralUtils.CAPABILITY_PERIPHERAL;
import static org.erling.elingcraft.utils.per.PeripheralUtils.PERIPHERAL;

public class PeripheralProvider <O extends BlockEntity> implements ICapabilityProvider {

    private final O blockEntity;
    private final Function<O, IPeripheral> factory;
    private @Nullable LazyOptional<IPeripheral> peripheral;

    private PeripheralProvider(O blockEntity, Function<O, IPeripheral> factory) {
        this.blockEntity = blockEntity;
        this.factory = factory;
    }

    public static <O extends BlockEntity> void attach(AttachCapabilitiesEvent<BlockEntity> event, O blockEntity, Function<O, IPeripheral> factory) {
        var provider = new PeripheralProvider<>(blockEntity, factory);
        event.addCapability(PERIPHERAL, provider);
        event.addListener(provider::invalidate);
    }

    private void invalidate() {
        if (peripheral != null) peripheral.invalidate();
        peripheral = null;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction direction) {
        if (capability != CAPABILITY_PERIPHERAL) return LazyOptional.empty();
        if (blockEntity.isRemoved()) return LazyOptional.empty();

        var peripheral = this.peripheral;
        return (peripheral == null ? (this.peripheral = LazyOptional.of(() -> factory.apply(blockEntity))) : peripheral).cast();
    }
}
