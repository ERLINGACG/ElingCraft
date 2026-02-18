package org.erling.elingcraft.gmissile;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import static org.erling.elingcraft.ELingCraft.MODID;
import static org.erling.elingcraft.data.res.DeferredResource.SOUND_EVENTS;
@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GMissileSounds {
    public static final RegistryObject<SoundEvent> MISSILE_FLY = registerSound("i_artyfall");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation id = new ResourceLocation(MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }
}
