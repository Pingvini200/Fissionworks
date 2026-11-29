package com.pingvini200.fissionworks.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractNuclearMenu extends AbstractContainerMenu {
    protected final ContainerData data;
    private final int machineSlotCount;

    protected AbstractNuclearMenu(MenuType<?> type, int id, Inventory playerInv, ContainerData data, int machineSlotCount, int invY) {
        super(type, id);
        this.data = data;
        this.machineSlotCount = machineSlotCount;
        addDataSlots(data);
        addPlayerInventory(playerInv, invY);
    }

    protected void addPlayerInventory(Inventory playerInv, int startY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, startY + 58));
        }
    }

    public ContainerData getData() {
        return data;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            int playerStart = 0;
            int playerEnd = 36;
            int machineStart = 36;
            int machineEnd = 36 + machineSlotCount;

            if (index >= machineStart) {
                if (!moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
            } else {
                if (machineSlotCount == 0 || !moveItemStackTo(stack, machineStart, machineEnd, false)) return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }
}
