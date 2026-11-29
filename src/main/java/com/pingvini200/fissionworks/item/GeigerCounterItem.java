package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.radiation.RadiationHandler;
import com.pingvini200.fissionworks.radiation.RadiationRegistry;
import com.pingvini200.fissionworks.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class GeigerCounterItem extends Item {
    public GeigerCounterItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            float chunkRad = ChunkRadiationData.get(serverLevel).getRadiation(player.chunkPosition());
            float invRad = RadiationHandler.computeInventoryRadiation(player);
            float protection = RadiationRegistry.getArmorProtection(player);
            float dose = player.getData(ModAttachments.PLAYER_RADIATION.get());
            float netRate = (chunkRad + invRad) * (1.0f - protection);

            player.displayClientMessage(Component.translatable("message.fissionworks.geiger.header")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
            player.displayClientMessage(Component.translatable("message.fissionworks.geiger.chunk",
                    String.format("%.2f", chunkRad)).withStyle(chunkRad > 5 ? ChatFormatting.RED : ChatFormatting.GREEN), false);
            player.displayClientMessage(Component.translatable("message.fissionworks.geiger.inventory",
                    String.format("%.2f", invRad)).withStyle(invRad > 1 ? ChatFormatting.YELLOW : ChatFormatting.GREEN), false);
            player.displayClientMessage(Component.translatable("message.fissionworks.geiger.shielding",
                    String.format("%.1f%%", protection * 100.0f),
                    String.format("%.2f", netRate)).withStyle(ChatFormatting.AQUA), false);
            player.displayClientMessage(Component.translatable("message.fissionworks.geiger.dose",
                    String.format("%.1f", dose)).withStyle(dose >= 400 ? ChatFormatting.RED : (dose >= 150 ? ChatFormatting.YELLOW : ChatFormatting.GREEN)), false);

            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, 1.8f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.fissionworks.geiger_counter").withStyle(ChatFormatting.GRAY));
    }
}
