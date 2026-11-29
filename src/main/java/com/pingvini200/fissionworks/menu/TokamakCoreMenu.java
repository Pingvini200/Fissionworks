package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.machine.TokamakCoreBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class TokamakCoreMenu extends AbstractNuclearMenu {
    private final BlockPos corePos;

    public TokamakCoreMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), null, new SimpleContainerData(8));
    }

    public TokamakCoreMenu(int id, Inventory playerInv, BlockPos pos, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.TOKAMAK_CORE.get(), id, playerInv, data, 2, 92);
        this.corePos = pos;
        BlockEntity resolved = be != null ? be : playerInv.player.level().getBlockEntity(pos);
        ItemStackHandler inv = resolved instanceof TokamakCoreBlockEntity tc ? tc.getItems() : new ItemStackHandler(2);
        addSlot(new SlotItemHandler(inv, 0, 12, 26)); // Deuterium capsule slot
        addSlot(new SlotItemHandler(inv, 1, 12, 50)); // Tritium / He-3 capsule slot
    }

    public BlockPos getCorePos() {
        return corePos;
    }
}
