package com.pingvini200.fissionworks.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class NuclearMachineBlock<BE extends BlockEntity> extends Block implements EntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private final BiFunction<BlockPos, BlockState, BE> factory;
    private final Supplier<BlockEntityType<BE>> typeSupplier;
    private final BiConsumer<ServerLevel, BE> ticker;
    @Nullable
    private final Function<BE, ItemStackHandler> inventoryGetter;
    private final String tooltipKey;

    public NuclearMachineBlock(Properties properties,
                               BiFunction<BlockPos, BlockState, BE> factory,
                               Supplier<BlockEntityType<BE>> typeSupplier,
                               BiConsumer<ServerLevel, BE> ticker,
                               @Nullable Function<BE, ItemStackHandler> inventoryGetter,
                               String tooltipKey) {
        super(properties);
        this.factory = factory;
        this.typeSupplier = typeSupplier;
        this.ticker = ticker;
        this.inventoryGetter = inventoryGetter;
        this.tooltipKey = tooltipKey;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        if (type == typeSupplier.get()) {
            return (lvl, pos, st, be) -> {
                if (lvl instanceof ServerLevel sl) {
                    ticker.accept(sl, (BE) be);
                }
            };
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MenuProvider provider) {
                player.openMenu(provider, buf -> buf.writeBlockPos(pos));
            } else if (be instanceof CoolingTowerBlockEntity ct) {
                player.displayClientMessage(Component.literal(
                        String.format("[COOLING TOWER] Exhaust: %d mB | Water: %d mB",
                                ct.getExhaustIn().getFluidAmount(), ct.getWaterOut().getFluidAmount())
                ).withStyle(ChatFormatting.AQUA), true);
            } else if (be instanceof DecontaminatorBlockEntity dc) {
                player.displayClientMessage(Component.literal(
                        String.format("[DECONTAMINATOR] Energy: %d / %d FE (scrubs 3x3 chunks)",
                                dc.getEnergy().getEnergyStored(), dc.getEnergy().getMaxEnergyStored())
                ).withStyle(ChatFormatting.GREEN), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && inventoryGetter != null) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                ItemStackHandler inv = inventoryGetter.apply((BE) be);
                if (inv != null) {
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (!s.isEmpty()) {
                            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
                        }
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
