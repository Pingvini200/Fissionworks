package com.pingvini200.fissionworks.registry;

import com.mojang.serialization.Codec;
import com.pingvini200.fissionworks.Fissionworks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Fissionworks.MOD_ID);

    /** Fuel rod depletion from 0.0 (fresh) to 1.0 (fully spent). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> FUEL_DEPLETION =
            DATA_COMPONENTS.registerComponentType("fuel_depletion", builder -> builder
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT));

    /** Xenon-135 neutron poisoning level from 0.0 to 100.0. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> FUEL_XENON =
            DATA_COMPONENTS.registerComponentType("fuel_xenon", builder -> builder
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT));

    /** Linked RBMK core anchor BlockPos stored on the Reactor Wrench. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINKED_POS =
            DATA_COMPONENTS.registerComponentType("linked_pos", builder -> builder
                    .persistent(BlockPos.CODEC)
                    .networkSynchronized(BlockPos.STREAM_CODEC));

    private ModDataComponents() {}
}
