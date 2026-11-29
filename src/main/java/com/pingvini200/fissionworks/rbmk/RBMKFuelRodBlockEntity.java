package com.pingvini200.fissionworks.rbmk;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import com.pingvini200.fissionworks.item.FuelRodItem;
import com.pingvini200.fissionworks.item.FuelType;
import com.pingvini200.fissionworks.menu.RBMKFuelRodMenu;
import com.pingvini200.fissionworks.radiation.ChunkRadiationData;
import com.pingvini200.fissionworks.registry.ModBlockEntities;
import com.pingvini200.fissionworks.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * RBMK Fuel Channel: houses a single Nuclear Fuel Rod, simulates HBM-style directional neutron
 * flux propagation (fast vs thermal), Xenon-135 poisoning, fuel depletion, and high-temp meltdowns.
 */
public class RBMKFuelRodBlockEntity extends RBMKColumnBlockEntity implements MenuProvider {
    public static final int FLUX_RANGE = 4;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof FuelRodItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private float lastEmittedFlux = 0.0f;
    private float xenonLevel = 0.0f;

    public final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> Math.round(temperature * 10.0f);
                case 1 -> Math.round(lastEmittedFlux * 10.0f);
                case 2 -> Math.round(xenonLevel * 10.0f);
                case 3 -> {
                    ItemStack rod = inventory.getStackInSlot(0);
                    yield rod.getItem() instanceof FuelRodItem ? Math.round((1.0f - FuelRodItem.getDepletion(rod)) * 1000.0f) : 0;
                }
                case 4 -> columnHeight;
                case 5 -> getLidType();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 6;
        }
    };

    public RBMKFuelRodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RBMK_FUEL_ROD.get(), pos, state);
    }

    @Override
    public String getColumnTag() {
        return "FUEL";
    }

    @Override
    public int getColumnTypeId() {
        return 1;
    }

    private final IItemHandler automationHandler = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.getItem() instanceof FuelRodItem; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inventory.insertItem(slot, stack, simulate);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            // Only allow pipes/hoppers to auto-extract SPENT fuel rods or bred Tritium Capsules!
            ItemStack cur = inventory.getStackInSlot(slot);
            if (cur.isEmpty() || cur.getItem() instanceof FuelRodItem) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(slot, amount, simulate);
        }
    };

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationHandler() {
        return automationHandler;
    }

    public float getLastEmittedFlux() {
        return lastEmittedFlux;
    }

    public float getXenonLevel() {
        return xenonLevel;
    }

    /**
     * Iconic Chernobyl / HBM Graphite-Tip AZ-5 Positive Reactivity Spike:
     * Slamming AZ-5 on a hot (>750C), Xenon-poisoned (>30%) channel triggers a sudden power surge!
     */
    public boolean triggerGraphiteTipSpike() {
        if (this.temperature >= 750.0f && this.xenonLevel >= 30.0f && !inventory.getStackInSlot(0).isEmpty()) {
            addHeat(135.0f * getHeightScale());
            this.xenonLevel = Math.max(0.0f, this.xenonLevel - 15.0f);
            setChanged();
            return true;
        }
        return false;
    }

    @Override
    protected float getMeltdownTemperature() {
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack.getItem() instanceof FuelRodItem rod) {
            return rod.getFuelType().meltingPoint;
        }
        return MELTDOWN_TEMP;
    }

    @Override
    protected void tickColumn(ServerLevel level) {
        ItemStack stack = inventory.getStackInSlot(0);
        boolean hasRod = stack.getItem() instanceof FuelRodItem;
        BlockState curState = getBlockState();
        if (curState.hasProperty(RBMKFuelRodBlock.ACTIVE) && curState.getValue(RBMKFuelRodBlock.ACTIVE) != hasRod) {
            level.setBlock(worldPosition, curState.setValue(RBMKFuelRodBlock.ACTIVE, hasRod), 3);
        }

        if (!hasRod) {
            this.lastEmittedFlux = 0.0f;
            this.xenonLevel = Math.max(0.0f, this.xenonLevel - 0.05f);
            return;
        }

        FuelRodItem rodItem = (FuelRodItem) stack.getItem();
        FuelType fuel = rodItem.getFuelType();
        float depletion = FuelRodItem.getDepletion(stack);

        // Non-fissile Lithium-6 Target Rod: absorbs incoming RBMK neutron flux to breed a Tritium Capsule!
        if (fuel == FuelType.LITHIUM_TARGET) {
            float absorbed = this.lastThermalFlux * fuel.thermalSensitivity + this.lastFastFlux * 0.5f;
            this.lastEmittedFlux = 0.0f;
            if (absorbed > 0.1f) {
                addHeat(absorbed * fuel.heatPerFlux);
                float next = depletion + (absorbed * 0.25f) / fuel.lifetimeTicks;
                if (next >= 1.0f) {
                    inventory.setStackInSlot(0, new ItemStack(fuel.getSpentItem()));
                } else {
                    FuelRodItem.setDepletion(stack, next);
                }
            }
            return;
        }

        float xenon = FuelRodItem.getXenon(stack);

        // Reactivity calculation: thermal neutrons are far more effective than fast neutrons!
        float incomingEffective = this.lastThermalFlux * fuel.thermalSensitivity + this.lastFastFlux * 0.45f;
        float baseFlux = fuel.selfFlux + incomingEffective;

        // Nearby Boron Control Rod proximity dampening (within 1 block cardinally or diagonally)
        // Ensures lowering rods / hitting AZ-5 actively suppresses local fission reactivity!
        float maxAdjacentRod = 0.0f;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (level.getBlockEntity(worldPosition.offset(dx, 0, dz)) instanceof RBMKControlRodBlockEntity ctrl) {
                    float weight = (dx == 0 || dz == 0) ? 1.0f : 0.7f;
                    maxAdjacentRod = Math.max(maxAdjacentRod, ctrl.getInsertion() * weight);
                }
            }
        }
        float controlRodFactor = 1.0f - (maxAdjacentRod * 0.72f);

        // Positive void / high-temperature reactivity feedback for MOX / HEU / Pu-239
        float tempMultiplier = 1.0f;
        if (fuel.highTempBoost && this.temperature > 650.0f) {
            tempMultiplier += Math.min(1.5f, (this.temperature - 650.0f) / 600.0f);
        }

        // Xenon-135 neutron poisoning attenuates fission reactivity
        float xenonFactor = Math.max(0.15f, 1.0f - (xenon / 130.0f));
        float reactivity = Math.min(220.0f, baseFlux * controlRodFactor * tempMultiplier * xenonFactor);

        // Update Xenon-135 (produced by fission, burned off by high neutron flux)
        float xeGen = (reactivity * 0.008f) * fuel.xenonRate;
        float xeBurn = (reactivity * reactivity) * 0.00018f + 0.015f;
        xenon = Math.max(0.0f, Math.min(100.0f, xenon + xeGen - xeBurn));
        this.xenonLevel = xenon;
        FuelRodItem.setXenon(stack, xenon);

        // Emit fast neutrons in 4 cardinal directions (scaled by vertical column height 1..5!)
        float hScale = getHeightScale();
        float emitted = ((fuel.fluxYield * 0.45f) + (reactivity * 0.95f)) * controlRodFactor * hScale;
        this.lastEmittedFlux = emitted;
        emitNeutronRays(level, emitted * 0.30f);

        // Heat generation proportional to reactivity & column height
        float heatMult = FissionworksConfig.RBMK_HEAT_MULTIPLIER.get().floatValue();
        float heatGain = reactivity * fuel.heatPerFlux * 0.95f * heatMult * hScale;
        addHeat(heatGain);

        // HBM Open-Lid Radiation Hazard: unshielded open fuel channels leak gamma/neutron rads upward!
        if (FissionworksConfig.ENABLE_RADIATION.get() && level.getGameTime() % 20 == 0 && emitted > 0.5f) {
            int lid = getLidType();
            float leakMult = lid == 0 ? 1.0f : (lid == 2 ? 0.10f : 0.0f);
            if (leakMult > 0.0f) {
                float radLeak = (0.35f + emitted * 0.025f) * leakMult;
                ChunkRadiationData.get(level).addRadiation(level.getChunkAt(worldPosition).getPos(), radLeak);
            }
        }

        // Critical overheat alarm siren when approaching melting point (>80% of meltdown temp)
        if (this.temperature >= getMeltdownTemperature() * 0.80f && level.getGameTime() % 50 == 0) {
            level.playSound(null, worldPosition, ModSounds.MELTDOWN_SIREN.get(), SoundSource.BLOCKS, 0.9f, 1.0f);
        }

        // Deplete fuel rod proportionally to reactivity
        float step = Math.max(0.5f, reactivity * 0.12f) / fuel.lifetimeTicks;
        float nextDepletion = depletion + step;
        if (nextDepletion >= 1.0f) {
            inventory.setStackInSlot(0, new ItemStack(fuel.getSpentItem()));
        } else {
            FuelRodItem.setDepletion(stack, nextDepletion);
        }
    }

    private void emitNeutronRays(ServerLevel level, float rayFlux) {
        if (rayFlux <= 0.01f) return;
        for (Direction dir : HORIZONTAL) {
            float fast = rayFlux;
            float thermal = 0.0f;
            for (int dist = 1; dist <= FLUX_RANGE; dist++) {
                BlockPos targetPos = worldPosition.relative(dir, dist);
                BlockEntity be = level.getBlockEntity(targetPos);
                if (!(be instanceof RBMKColumnBlockEntity col)) {
                    break; // Neutrons escape into air/walls
                }

                if (col instanceof RBMKAbsorberBlockEntity) {
                    // Boron absorber terminates neutron beam
                    break;
                } else if (col instanceof RBMKControlRodBlockEntity ctrl) {
                    float pass = 1.0f - ctrl.getInsertion();
                    fast *= pass;
                    thermal *= pass;
                    if (fast + thermal < 0.05f) break;
                } else if (col instanceof RBMKModeratorBlockEntity) {
                    // Graphite thermalizes 75% of fast neutrons into thermal neutrons!
                    float converted = fast * 0.75f;
                    fast -= converted;
                    thermal += converted;
                } else if (col instanceof RBMKReflectorBlockEntity) {
                    // Reflect 65% of remaining flux back into originating fuel rod
                    this.receiveNeutrons(fast * 0.65f, thermal * 0.65f);
                    break;
                } else if (col instanceof RBMKFuelRodBlockEntity otherFuel) {
                    otherFuel.receiveNeutrons(fast, thermal);
                    // Partial attenuation as neutrons pass through fuel rod
                    fast *= 0.45f;
                    thermal *= 0.25f;
                } else if (col instanceof RBMKOutgasserBlockEntity outgasser) {
                    // HBM Outgasser / Irradiator absorbs neutron flux to transmute materials!
                    outgasser.receiveNeutrons(fast, thermal);
                    fast *= 0.50f;
                    thermal *= 0.30f;
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inv", inventory.serializeNBT(registries));
        tag.putFloat("Emit", lastEmittedFlux);
        tag.putFloat("Xe", xenonLevel);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inv")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inv"));
        }
        lastEmittedFlux = tag.getFloat("Emit");
        xenonLevel = tag.getFloat("Xe");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.fissionworks.rbmk_fuel_rod");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        return new RBMKFuelRodMenu(containerId, playerInv, this, this.dataAccess);
    }
}
