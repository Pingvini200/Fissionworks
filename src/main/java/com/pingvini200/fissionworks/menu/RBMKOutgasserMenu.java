package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.rbmk.RBMKOutgasserBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RBMKOutgasserMenu extends AbstractNuclearMenu {
    public RBMKOutgasserMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(5));
    }

    public RBMKOutgasserMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.RBMK_OUTGASSER.get(), id, playerInv, data, 2, 84);
        ItemStackHandler handler = be instanceof RBMKOutgasserBlockEntity out ? out.getItems() : new ItemStackHandler(2);
        addSlot(new SlotItemHandler(handler, 0, 44, 34));
        addSlot(new SlotItemHandler(handler, 1, 116, 34));
    }
}
