package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.machine.ChemicalConverterBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ChemicalConverterMenu extends AbstractNuclearMenu {
    public ChemicalConverterMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(6));
    }

    public ChemicalConverterMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.CHEMICAL_CONVERTER.get(), id, playerInv, data, 4, 84);
        ItemStackHandler inv = be instanceof ChemicalConverterBlockEntity cc ? cc.getItems() : new ItemStackHandler(4);
        addSlot(new SlotItemHandler(inv, 0, 44, 26));  // Primary solid input
        addSlot(new SlotItemHandler(inv, 1, 44, 50));  // Bucket / fluid slot
        addSlot(new SlotItemHandler(inv, 2, 116, 26)); // Primary output
        addSlot(new SlotItemHandler(inv, 3, 116, 50)); // Secondary output (waste / byproduct)
    }
}
