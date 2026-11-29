package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.machine.GasCentrifugeBlockEntity;
import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class GasCentrifugeMenu extends AbstractNuclearMenu {
    public GasCentrifugeMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(6));
    }

    public GasCentrifugeMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.GAS_CENTRIFUGE.get(), id, playerInv, data, 3, 84);
        ItemStackHandler inv = be instanceof GasCentrifugeBlockEntity gc ? gc.getItems() : new ItemStackHandler(3);
        addSlot(new SlotItemHandler(inv, 0, 44, 36));  // Pellet / UF6 bucket input
        addSlot(new SlotItemHandler(inv, 1, 116, 26)); // Enriched output
        addSlot(new SlotItemHandler(inv, 2, 116, 50)); // Depleted tails
    }
}
