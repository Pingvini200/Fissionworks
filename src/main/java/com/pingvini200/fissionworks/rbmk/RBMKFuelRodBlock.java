package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RBMKFuelRodBlock extends RBMKColumnBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public RBMKFuelRodBlock(Properties properties) {
        super(properties, RBMKFuelRodBlockEntity::new, ModBlockEntities.RBMK_FUEL_ROD, "tooltip.fissionworks.rbmk_fuel_rod");
        registerDefaultState(stateDefinition.any().setValue(STACKED, false).setValue(LID, 0).setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE)) {
            if (random.nextFloat() < 0.25f) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        pos.getX() + 0.35 + random.nextDouble() * 0.3,
                        pos.getY() + 1.08,
                        pos.getZ() + 0.35 + random.nextDouble() * 0.3,
                        0.0, 0.025, 0.0);
            }
            if (random.nextFloat() < 0.18f) {
                level.addParticle(ParticleTypes.GLOW,
                        pos.getX() + 0.32 + random.nextDouble() * 0.36,
                        pos.getY() + 1.06,
                        pos.getZ() + 0.32 + random.nextDouble() * 0.36,
                        0.0, 0.015, 0.0);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STACKED)) return InteractionResult.PASS;
        if (state.getValue(LID) > 0 && player.isShiftKeyDown()) {
            popLid(state, level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RBMKFuelRodBlockEntity be) {
            player.openMenu(be, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof RBMKFuelRodBlockEntity fuel) {
                ItemStack stack = fuel.getInventory().getStackInSlot(0);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
