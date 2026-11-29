package com.pingvini200.fissionworks.registry;

import com.pingvini200.fissionworks.Fissionworks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom Fissionworks sound events with full EN/RU subtitle support and resourcepack override compatibility.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, Fissionworks.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GEIGER_CLICK = register("geiger_click");
    public static final DeferredHolder<SoundEvent, SoundEvent> AZ5_ALARM = register("az5_alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> MELTDOWN_SIREN = register("meltdown_siren");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOKAMAK_IGNITE = register("tokamak_ignite");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOKAMAK_HUM = register("tokamak_hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> TURBINE_HUM = register("turbine_hum");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {}
}
