package com.pingvini200.fissionworks.network;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.client.ClientRadiationState;
import com.pingvini200.fissionworks.rbmk.RBMKConsoleBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Fissionworks.MOD_ID).versioned("1");
        registrar.playToClient(
                SyncRadiationPayload.TYPE,
                SyncRadiationPayload.STREAM_CODEC,
                ModNetworking::handleSyncRadiation
        );
        registrar.playToServer(
                RBMKConsoleActionPayload.TYPE,
                RBMKConsoleActionPayload.STREAM_CODEC,
                ModNetworking::handleConsoleAction
        );
    }

    private static void handleSyncRadiation(SyncRadiationPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientRadiationState.update(
                payload.dose(), payload.ambientRate(), payload.absorbedRate(), payload.protection(), payload.visible()
        ));
    }

    private static void handleConsoleAction(RBMKConsoleActionPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            if (player.blockPosition().distSqr(payload.consolePos()) > 256) return;
            BlockEntity be = player.level().getBlockEntity(payload.consolePos());
            if (be instanceof RBMKConsoleBlockEntity console) {
                switch (payload.action()) {
                    case 0 -> console.triggerAz5Scram(player);
                    case 1 -> console.adjustAllControlRods(-0.10f); // withdraw 10% (more power)
                    case 2 -> console.adjustAllControlRods(0.10f);  // insert 10% (less power)
                    case 3 -> console.setAllControlRods(0.0f);      // full withdraw (0%)
                }
            } else if (be instanceof com.pingvini200.fissionworks.machine.TokamakCoreBlockEntity tokamak && payload.action() == 10) {
                tokamak.toggleIgnition();
            }
        });
    }

    public record SyncRadiationPayload(float dose, float ambientRate, float absorbedRate, float protection, boolean visible)
            implements CustomPacketPayload {
        public static final Type<SyncRadiationPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, "sync_radiation"));

        public static final StreamCodec<ByteBuf, SyncRadiationPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, SyncRadiationPayload::dose,
                ByteBufCodecs.FLOAT, SyncRadiationPayload::ambientRate,
                ByteBufCodecs.FLOAT, SyncRadiationPayload::absorbedRate,
                ByteBufCodecs.FLOAT, SyncRadiationPayload::protection,
                ByteBufCodecs.BOOL, SyncRadiationPayload::visible,
                SyncRadiationPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RBMKConsoleActionPayload(BlockPos consolePos, int action) implements CustomPacketPayload {
        public static final Type<RBMKConsoleActionPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, "rbmk_console_action"));

        public static final StreamCodec<ByteBuf, RBMKConsoleActionPayload> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, RBMKConsoleActionPayload::consolePos,
                ByteBufCodecs.VAR_INT, RBMKConsoleActionPayload::action,
                RBMKConsoleActionPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private ModNetworking() {}
}
