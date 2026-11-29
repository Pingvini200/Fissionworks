package com.pingvini200.fissionworks.radiation;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.network.ModNetworking;
import com.pingvini200.fissionworks.registry.ModAttachments;
import com.pingvini200.fissionworks.registry.ModItems;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Server-side radiation simulation:
 * - Ticks chunk radiation decay & diffusion once per second.
 * - Evaluates player exposure (chunk + unshielded inventory * (1 - hazmat)),
 *   applies staged radiation sickness, plays Geiger counter clicks, and syncs HUD state.
 */
public final class RadiationHandler {

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!FissionworksConfig.ENABLE_RADIATION.get()) return;
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (serverLevel.getGameTime() % 20 == 0) {
                ChunkRadiationData.get(serverLevel).tickSecond();
            }
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!FissionworksConfig.ENABLE_RADIATION.get()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0) return;

        ServerLevel level = player.serverLevel();
        float chunkRad = ChunkRadiationData.get(level).getRadiation(player.chunkPosition());
        float invRad = computeInventoryRadiation(player);
        float protection = RadiationRegistry.getArmorProtection(player);
        float rawTotal = chunkRad + invRad;
        float absorbed = rawTotal * (1.0f - protection);

        float dose = player.getData(ModAttachments.PLAYER_RADIATION.get());
        if (!player.isCreative() && !player.isSpectator()) {
            if (absorbed > 0.01f) {
                dose = Math.min(1200.0f, dose + absorbed);
            } else if (dose > 0.0f) {
                // Slow biological recovery when in a clean area
                dose = Math.max(0.0f, dose - 0.15f);
            }
            player.setData(ModAttachments.PLAYER_RADIATION.get(), dose);
            applySicknessEffects(player, dose);
        }

        // Geiger counter crackling when carried in inventory
        if (rawTotal > 0.15f && hasGeigerCounter(player)) {
            float pitch = Math.min(1.4f, 0.85f + (rawTotal / 45.0f));
            float vol = Math.min(0.65f, 0.20f + (rawTotal / 60.0f));
            level.playSound(null, player.blockPosition(), ModSounds.GEIGER_CLICK.get(), SoundSource.PLAYERS, vol, pitch);
        }

        boolean showHud = hasGeigerCounter(player) || protection > 0.0f || dose > 1.0f || rawTotal > 0.1f;
        PacketDistributor.sendToPlayer(player, new ModNetworking.SyncRadiationPayload(
                dose, rawTotal, absorbed, protection, showHud
        ));
    }

    public static float computeInventoryRadiation(Player player) {
        float total = 0.0f;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                float rad = RadiationRegistry.getItemRadiation(stack);
                if (rad > 0.0f) {
                    total += rad * Math.min(stack.getCount(), 64);
                }
            }
        }
        return total;
    }

    private static boolean hasGeigerCounter(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.GEIGER_COUNTER.get()) || stack.is(ModItems.RADIATION_DOSIMETER.get())) {
                return true;
            }
        }
        return false;
    }

    private static void applySicknessEffects(ServerPlayer player, float dose) {
        if (dose >= 200.0f) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
        }
        if (dose >= 400.0f) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, true, false));
        }
        if (dose >= 650.0f) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, true, false));
        }
        if (dose >= 900.0f) {
            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1, true, false));
            player.hurt(player.damageSources().magic(), 2.5f);
        }
    }

    private RadiationHandler() {}
}
