package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class RBMKConsoleMenu extends AbstractContainerMenu {
    private final BlockPos consolePos;
    private final ContainerData data;

    public RBMKConsoleMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, buf.readBlockPos(), new SimpleContainerData(102));
    }

    public RBMKConsoleMenu(int id, Inventory playerInv, BlockPos consolePos, ContainerData data) {
        super(ModMenuTypes.RBMK_CONSOLE.get(), id);
        this.consolePos = consolePos;
        this.data = data;
        addDataSlots(data);
    }

    public BlockPos getConsolePos() {
        return consolePos;
    }

    public ContainerData getData() {
        return data;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
