package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;

public class RBMKBoilerMenu extends AbstractNuclearMenu {
    public RBMKBoilerMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(4));
    }

    public RBMKBoilerMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.RBMK_BOILER.get(), id, playerInv, data, 0, 84);
    }
}
