package com.pingvini200.fissionworks.registry;

import com.mojang.serialization.Codec;
import com.pingvini200.fissionworks.Fissionworks;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Fissionworks.MOD_ID);

    /** Accumulated radiation dose in RAD (0..1000+). */
    public static final Supplier<AttachmentType<Float>> PLAYER_RADIATION =
            ATTACHMENTS.register("player_radiation", () ->
                    AttachmentType.builder(() -> 0.0f)
                            .serialize(Codec.FLOAT)
                            .copyOnDeath()
                            .build());

    private ModAttachments() {}
}
