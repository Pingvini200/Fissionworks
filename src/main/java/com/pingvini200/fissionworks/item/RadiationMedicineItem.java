package com.pingvini200.fissionworks.item;

import com.pingvini200.fissionworks.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * RadAway & Potassium Iodide Pills for curing accumulated radiation sickness.
 */
public class RadiationMedicineItem extends Item {
    private final float radReduction;
    private final boolean grantsResistance;

    public RadiationMedicineItem(float radReduction, boolean grantsResistance, Properties properties) {
        super(properties);
        this.radReduction = radReduction;
        this.grantsResistance = grantsResistance;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            float current = player.getData(ModAttachments.PLAYER_RADIATION.get());
            float next = Math.max(0.0f, current - radReduction);
            player.setData(ModAttachments.PLAYER_RADIATION.get(), next);

            if (grantsResistance) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 120, 0));
            }
            if (next < 200.0f) {
                player.removeEffect(MobEffects.CONFUSION);
                player.removeEffect(MobEffects.WEAKNESS);
            }

            player.displayClientMessage(Component.translatable("message.fissionworks.medicine_used",
                    String.format("%.1f", current - next), String.format("%.1f", next))
                    .withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8f, 1.1f);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.fissionworks.medicine",
                String.format("-%.0f RAD", radReduction)).withStyle(ChatFormatting.GREEN));
    }
}
