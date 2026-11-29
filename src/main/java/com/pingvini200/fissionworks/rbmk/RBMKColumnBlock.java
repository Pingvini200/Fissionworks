package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Base HBM-style modular RBMK Column Block:
 * - Stackable 1..5 blocks vertically (lower blocks seamlessly become ribbed column shafts!).
 * - Removable HBM radiation shield lids: 0 = Open (leaks rads when active!), 1 = Concrete/Lead Shield Lid, 2 = Lead-Glass Viewing Lid.
 */
public class RBMKColumnBlock extends Block implements EntityBlock {
    public static final BooleanProperty STACKED = BooleanProperty.create("stacked");
    /** 0 = Open Top, 1 = Heavy Shield Lid (100% shielded), 2 = Lead-Glass Viewing Lid (90% shielded). */
    public static final IntegerProperty LID = IntegerProperty.create("lid", 0, 2);

    private final BiFunction<BlockPos, BlockState, ? extends RBMKColumnBlockEntity> beFactory;
    private final Supplier<? extends BlockEntityType<? extends RBMKColumnBlockEntity>> beTypeSupplier;
    private final String tooltipKey;

    public RBMKColumnBlock(Properties properties,
                           BiFunction<BlockPos, BlockState, ? extends RBMKColumnBlockEntity> beFactory,
                           Supplier<? extends BlockEntityType<? extends RBMKColumnBlockEntity>> beTypeSupplier,
                           String tooltipKey) {
        super(properties);
        this.beFactory = beFactory;
        this.beTypeSupplier = beTypeSupplier;
        this.tooltipKey = tooltipKey;
        registerDefaultState(stateDefinition.any().setValue(STACKED, false).setValue(LID, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STACKED, LID);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean hasSameAbove = ctx.getLevel().getBlockState(ctx.getClickedPos().above()).is(this);
        return defaultBlockState().setValue(STACKED, hasSameAbove).setValue(LID, 0);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.UP) {
            boolean hasSameAbove = neighborState.is(this);
            int lid = hasSameAbove ? 0 : state.getValue(LID);
            return state.setValue(STACKED, hasSameAbove).setValue(LID, lid);
        }
        return super.updateShape(state, dir, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(STACKED)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int curLid = state.getValue(LID);

        // Install Concrete/Lead Shield Lid (100% shielding)
        if (curLid == 0 && (stack.is(ModItems.RBMK_LID.get()) || stack.is(ModItems.LEAD_PLATE.get()))) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LID, 1), 3);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.55f, 1.3f);
                player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.lid_installed")
                        .withStyle(ChatFormatting.GREEN), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Install Lead-Glass Viewing Lid (90% shielding, see Cherenkov core!)
        if (curLid == 0 && (stack.is(ModItems.RBMK_GLASS_LID.get()) || stack.is(Items.GLASS) || stack.is(Items.TINTED_GLASS))) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LID, 2), 3);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
                player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.glass_lid_installed")
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Remove lid with Reactor Wrench (Shift+RMB)
        if (curLid > 0 && player.isShiftKeyDown() && stack.is(ModItems.REACTOR_WRENCH.get())) {
            popLid(state, level, pos, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(STACKED) && state.getValue(LID) > 0 && player.isShiftKeyDown()) {
            popLid(state, level, pos, player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    protected void popLid(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            int cur = state.getValue(LID);
            level.setBlock(pos, state.setValue(LID, 0), 3);
            ItemStack drop = new ItemStack(cur == 2 ? ModItems.RBMK_GLASS_LID.get() : ModItems.RBMK_LID.get());
            if (!player.getAbilities().instabuild && !player.addItem(drop)) {
                popResource(level, pos.above(), drop);
            }
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.65f, 0.9f);
            player.displayClientMessage(Component.translatable("message.fissionworks.rbmk.lid_removed")
                    .withStyle(ChatFormatting.YELLOW), true);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return beFactory.apply(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        if (type == beTypeSupplier.get()) {
            return (lvl, pos, st, be) -> {
                if (lvl instanceof ServerLevel sl && be instanceof RBMKColumnBlockEntity col) {
                    col.tickServer(sl);
                }
            };
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.fissionworks.rbmk_stackable").withStyle(ChatFormatting.DARK_AQUA));
    }
}
