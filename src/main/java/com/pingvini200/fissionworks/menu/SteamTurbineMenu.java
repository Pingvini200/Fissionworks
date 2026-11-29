package com.pingvini200.fissionworks.menu;

import com.pingvini200.fissionworks.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SteamTurbineMenu extends AbstractNuclearMenu {
    public SteamTurbineMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv, playerInv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(5));
    }

    public SteamTurbineMenu(int id, Inventory playerInv, BlockEntity be, ContainerData data) {
        super(ModMenuTypes.STEAM_TURBINE.get(), id, playerInv, data, 0, 84);
    }
}
