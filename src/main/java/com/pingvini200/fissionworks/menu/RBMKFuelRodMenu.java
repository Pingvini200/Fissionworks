package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.rbmk.RBMKFuelRodBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RBMKFuelRodMenu extends AbstractNuclearMenu {
    public RBMKFuelRodMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(4));
    }

    public RBMKFuelRodMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.RBMK_FUEL_ROD.get(), id, playerInv, data, 1, 84);
        ItemStackHandler handler = be instanceof RBMKFuelRodBlockEntity fuel ? fuel.getInventory() : new ItemStackHandler(1);
        addSlot(new SlotItemHandler(handler, 0, 80, 32));
    }
}
