package com.pingvini200.fissionworks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FissionworksConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_MELTDOWNS;
    public static final ModConfigSpec.DoubleValue MELTDOWN_EXPLOSION_RADIUS;
    public static final ModConfigSpec.BooleanValue ENABLE_RADIATION;
    public static final ModConfigSpec.DoubleValue RADIATION_DECAY_RATE;
    public static final ModConfigSpec.DoubleValue RBMK_HEAT_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue TURBINE_FE_MULTIPLIER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("RBMK Reactor Physics Settings").push("rbmk");
        ENABLE_MELTDOWNS = builder
                .comment("Allow overheated RBMK fuel columns (>1500C) to melt down, explode, and spawn Corium.")
                .define("enableMeltdowns", true);
        MELTDOWN_EXPLOSION_RADIUS = builder
                .comment("Explosion radius of an RBMK meltdown event.")
                .defineInRange("meltdownExplosionRadius", 6.0, 1.0, 24.0);
        RBMK_HEAT_MULTIPLIER = builder
                .comment("Global multiplier for RBMK fission heat & steam output.")
                .defineInRange("heatMultiplier", 1.0, 0.1, 10.0);
        builder.pop();

        builder.comment("Steam Turbine & Power Settings").push("power");
        TURBINE_FE_MULTIPLIER = builder
                .comment("Global FE output multiplier for the Industrial Steam Turbine.")
                .defineInRange("turbineFeMultiplier", 1.0, 0.1, 10.0);
        builder.pop();

        builder.comment("Chunk & Item Radiation Settings").push("radiation");
        ENABLE_RADIATION = builder
                .comment("Enable chunk radiation, radioactive item exposure, and radiation sickness.")
                .define("enableRadiation", true);
        RADIATION_DECAY_RATE = builder
                .comment("Fractional ambient chunk radiation decay per second (higher = faster natural cleanup).")
                .defineInRange("chunkDecayRate", 0.0005, 0.0, 0.1);
        builder.pop();

        SPEC = builder.build();
    }

    private FissionworksConfig() {}
}
