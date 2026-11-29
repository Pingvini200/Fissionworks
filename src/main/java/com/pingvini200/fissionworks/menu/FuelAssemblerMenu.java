package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.machine.FuelAssemblerBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class FuelAssemblerMenu extends AbstractNuclearMenu {
    public FuelAssemblerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(4));
    }

    public FuelAssemblerMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.FUEL_ASSEMBLER.get(), id, playerInv, data, 3, 84);
        ItemStackHandler inv = be instanceof FuelAssemblerBlockEntity fa ? fa.getItems() : new ItemStackHandler(3);
        addSlot(new SlotItemHandler(inv, 0, 38, 36));  // Empty Fuel Rod
        addSlot(new SlotItemHandler(inv, 1, 62, 36));  // 4x Fuel Pellets
        addSlot(new SlotItemHandler(inv, 2, 124, 36)); // Assembled RBMK Fuel Rod
    }
}
