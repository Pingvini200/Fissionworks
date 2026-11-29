package com.pingvini200.fissionworks.compat.jei;

import com.pingvini200.fissionworks.Fissionworks;
import com.pingvini200.fissionworks.item.FuelRodItem;
import com.pingvini200.fissionworks.item.FuelType;
import com.pingvini200.fissionworks.registry.ModBlocks;
import com.pingvini200.fissionworks.registry.ModFluids;
import com.pingvini200.fissionworks.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Optional native JEI plugin (also automatically bridged by EMI when JEI+EMI are installed).
 * Exposes all Chemical Converter / PUREX, Gas Centrifuge, Fuel Assembler & RBMK Fission cycles!
 */
@JeiPlugin
public class FissionworksJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Fissionworks.MOD_ID, "jei_plugin");

    public static final RecipeType<ProcessEntry> CHEMICAL_TYPE =
            RecipeType.create(Fissionworks.MOD_ID, "chemical_converter", ProcessEntry.class);
    public static final RecipeType<ProcessEntry> CENTRIFUGE_TYPE =
            RecipeType.create(Fissionworks.MOD_ID, "gas_centrifuge", ProcessEntry.class);
    public static final RecipeType<ProcessEntry> ASSEMBLER_TYPE =
            RecipeType.create(Fissionworks.MOD_ID, "fuel_assembler", ProcessEntry.class);
    public static final RecipeType<ProcessEntry> RBMK_TYPE =
            RecipeType.create(Fissionworks.MOD_ID, "rbmk_fission", ProcessEntry.class);
    public static final RecipeType<ProcessEntry> OUTGASSER_TYPE =
            RecipeType.create(Fissionworks.MOD_ID, "rbmk_outgasser", ProcessEntry.class);

    public record ProcessEntry(
            List<ItemStack> itemInputs,
            FluidStack fluidInput,
            List<ItemStack> itemOutputs,
            FluidStack fluidOutput,
            String note
    ) {}

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        IGuiHelper gui = reg.getJeiHelpers().getGuiHelper();
        reg.addRecipeCategories(
                new NuclearProcessCategory(gui, CHEMICAL_TYPE, ModBlocks.CHEMICAL_CONVERTER.get().asItem(), "block.fissionworks.chemical_converter"),
                new NuclearProcessCategory(gui, CENTRIFUGE_TYPE, ModBlocks.GAS_CENTRIFUGE.get().asItem(), "block.fissionworks.gas_centrifuge"),
                new NuclearProcessCategory(gui, ASSEMBLER_TYPE, ModBlocks.FUEL_ASSEMBLER.get().asItem(), "block.fissionworks.fuel_assembler"),
                new NuclearProcessCategory(gui, RBMK_TYPE, ModBlocks.RBMK_FUEL_ROD.get().asItem(), "block.fissionworks.rbmk_fuel_rod"),
                new NuclearProcessCategory(gui, OUTGASSER_TYPE, ModBlocks.RBMK_OUTGASSER.get().asItem(), "block.fissionworks.rbmk_outgasser")
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
        reg.addRecipeCatalyst(new ItemStack(ModBlocks.CHEMICAL_CONVERTER.get()), CHEMICAL_TYPE);
        reg.addRecipeCatalyst(new ItemStack(ModBlocks.GAS_CENTRIFUGE.get()), CENTRIFUGE_TYPE);
        reg.addRecipeCatalyst(new ItemStack(ModBlocks.FUEL_ASSEMBLER.get()), ASSEMBLER_TYPE);
        reg.addRecipeCatalyst(new ItemStack(ModBlocks.RBMK_FUEL_ROD.get()), RBMK_TYPE);
        reg.addRecipeCatalyst(new ItemStack(ModBlocks.RBMK_OUTGASSER.get()), OUTGASSER_TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration reg) {
        // 1. Chemical Converter & PUREX
        reg.addRecipes(CHEMICAL_TYPE, List.of(
                new ProcessEntry(List.of(new ItemStack(ModItems.FLUORITE_GEM.get())), new FluidStack(Fluids.WATER, 500),
                        List.of(), new FluidStack(ModFluids.HF_SOURCE.get(), 1000), "120 FE/t | HF Synthesis"),
                new ProcessEntry(List.of(new ItemStack(ModItems.RAW_URANINITE.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.YELLOWCAKE_DUST.get(), 2)), FluidStack.EMPTY, "120 FE/t | Ore Milling"),
                new ProcessEntry(List.of(new ItemStack(ModItems.YELLOWCAKE_DUST.get())), new FluidStack(ModFluids.HF_SOURCE.get(), 500),
                        List.of(), new FluidStack(ModFluids.UF6_SOURCE.get(), 1000), "120 FE/t | Fluorination"),
                new ProcessEntry(List.of(new ItemStack(ModItems.BERYLLIUM_INGOT.get())), new FluidStack(Fluids.WATER, 1000),
                        List.of(new ItemStack(ModItems.DEUTERIUM_CAPSULE.get(), 2)), FluidStack.EMPTY, "120 FE/t | Heavy Water"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_LEU.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 1), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)), FluidStack.EMPTY, "PUREX Reprocessing"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_MEU.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 2), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)), FluidStack.EMPTY, "PUREX Reprocessing"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_HEU.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.PLUTONIUM_239_DUST.get(), 3), new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 1)), FluidStack.EMPTY, "PUREX Reprocessing"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_MOX.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 2), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 2)), FluidStack.EMPTY, "PUREX Reprocessing"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_TH.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.URANIUM_233_DUST.get(), 3), new ItemStack(ModItems.NUCLEAR_WASTE.get(), 1)), FluidStack.EMPTY, "Thorium Breeder -> U-233"),
                new ProcessEntry(List.of(new ItemStack(ModItems.SPENT_FUEL_ROD_PU.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.NEPTUNIUM_237_DUST.get(), 2), new ItemStack(ModItems.AMERICIUM_241_DUST.get(), 2)), FluidStack.EMPTY, "PUREX Reprocessing")
        ));

        // 2. Gas Centrifuge
        reg.addRecipes(CENTRIFUGE_TYPE, List.of(
                new ProcessEntry(List.of(), new FluidStack(ModFluids.UF6_SOURCE.get(), 1000),
                        List.of(new ItemStack(ModItems.LEU_235_PELLET.get(), 1), new ItemStack(ModItems.URANIUM_238_DUST.get(), 2)), FluidStack.EMPTY, "180 FE/t | Cascade Bonus"),
                new ProcessEntry(List.of(new ItemStack(ModItems.LEU_235_PELLET.get(), 3)), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.MEU_235_PELLET.get(), 1), new ItemStack(ModItems.URANIUM_238_DUST.get(), 1)), FluidStack.EMPTY, "Enrich LEU -> MEU"),
                new ProcessEntry(List.of(new ItemStack(ModItems.MEU_235_PELLET.get(), 3)), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.HEU_235_PELLET.get(), 1), new ItemStack(ModItems.URANIUM_238_DUST.get(), 1)), FluidStack.EMPTY, "Enrich MEU -> HEU"),
                new ProcessEntry(List.of(new ItemStack(ModItems.RAW_THORIUM.get(), 1)), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.THORIUM_232_DUST.get(), 2)), FluidStack.EMPTY, "Thorium Separation"),
                new ProcessEntry(List.of(new ItemStack(ModItems.TRITIUM_CAPSULE.get(), 2)), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.HELIUM_3_CAPSULE.get(), 1)), FluidStack.EMPTY, "Fusion Fuel: He-3")
        ));

        // 3. Fuel Rod Assembler
        reg.addRecipes(ASSEMBLER_TYPE, List.of(
                assembleEntry(ModItems.LEU_235_PELLET.get(), ModItems.FUEL_ROD_LEU_235.get(), "Starter Stable Fuel"),
                assembleEntry(ModItems.MEU_235_PELLET.get(), ModItems.FUEL_ROD_MEU_235.get(), "Medium Output Fuel"),
                assembleEntry(ModItems.HEU_235_PELLET.get(), ModItems.FUEL_ROD_HEU_235.get(), "High Flux (Watch Heat!)"),
                assembleEntry(ModItems.MOX_PELLET.get(), ModItems.FUEL_ROD_MOX.get(), "High-Temp Boost >650C"),
                assembleEntry(ModItems.TH_232_PELLET.get(), ModItems.FUEL_ROD_TH_232.get(), "Breeds U-233 in PUREX"),
                assembleEntry(ModItems.PU_239_PELLET.get(), ModItems.FUEL_ROD_PU_239.get(), "Extreme Flux Fuel"),
                assembleEntry(ModItems.LITHIUM_DUST.get(), ModItems.TARGET_ROD_LITHIUM.get(), "Breeds Tritium in RBMK")
        ));

        // 4. RBMK Fission & Neutron Breeding
        reg.addRecipes(RBMK_TYPE, List.of(
                fissionEntry(ModItems.FUEL_ROD_LEU_235.get()),
                fissionEntry(ModItems.FUEL_ROD_MEU_235.get()),
                fissionEntry(ModItems.FUEL_ROD_HEU_235.get()),
                fissionEntry(ModItems.FUEL_ROD_MOX.get()),
                fissionEntry(ModItems.FUEL_ROD_TH_232.get()),
                fissionEntry(ModItems.FUEL_ROD_PU_239.get()),
                fissionEntry(ModItems.TARGET_ROD_LITHIUM.get())
        ));

        // 5. HBM RBMK Outgasser / Neutron Irradiation Transmutation
        reg.addRecipes(OUTGASSER_TYPE, List.of(
                new ProcessEntry(List.of(new ItemStack(ModItems.LITHIUM_DUST.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.TRITIUM_CAPSULE.get())), FluidStack.EMPTY, "900 Flux | Tritium Breeding"),
                new ProcessEntry(List.of(new ItemStack(ModItems.URANIUM_238_DUST.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.PLUTONIUM_239_DUST.get())), FluidStack.EMPTY, "1500 Flux | Pu-239 Breeding"),
                new ProcessEntry(List.of(new ItemStack(ModItems.THORIUM_232_DUST.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.URANIUM_233_DUST.get())), FluidStack.EMPTY, "1300 Flux | U-233 Breeding"),
                new ProcessEntry(List.of(new ItemStack(ModItems.LEAD_INGOT.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(ModItems.POLONIUM_210_DUST.get())), FluidStack.EMPTY, "2000 Flux | Exotic Po-210"),
                new ProcessEntry(List.of(new ItemStack(ModItems.NUCLEAR_GRAPHITE_INGOT.get())), FluidStack.EMPTY,
                        List.of(new ItemStack(net.minecraft.world.item.Items.DIAMOND)), FluidStack.EMPTY, "2800 Flux | Neutron Compression")
        ));
    }

    private static ProcessEntry assembleEntry(net.minecraft.world.item.Item pellet, net.minecraft.world.item.Item rod, String note) {
        return new ProcessEntry(
                List.of(new ItemStack(ModItems.EMPTY_FUEL_ROD.get(), 1), new ItemStack(pellet, 4)),
                FluidStack.EMPTY,
                List.of(new ItemStack(rod, 1)),
                FluidStack.EMPTY,
                note
        );
    }

    private static ProcessEntry fissionEntry(FuelRodItem rod) {
        FuelType ft = rod.getFuelType();
        String note = ft == FuelType.LITHIUM_TARGET
                ? "Absorbs RBMK Flux -> Tritium Capsule"
                : String.format("Flux: %.0f | Melt: %.0fC | Xe: %.2f", ft.fluxYield, ft.meltingPoint, ft.xenonRate);
        return new ProcessEntry(
                List.of(new ItemStack(rod)),
                FluidStack.EMPTY,
                List.of(new ItemStack(ft.getSpentItem())),
                FluidStack.EMPTY,
                note
        );
    }

    private static class NuclearProcessCategory implements IRecipeCategory<ProcessEntry> {
        private final RecipeType<ProcessEntry> type;
        private final IDrawable icon;
        private final Component title;

        NuclearProcessCategory(IGuiHelper gui, RecipeType<ProcessEntry> type, net.minecraft.world.item.Item iconItem, String titleKey) {
            this.type = type;
            this.icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(iconItem));
            this.title = Component.translatable(titleKey);
        }

        @Override public RecipeType<ProcessEntry> getRecipeType() { return type; }
        @Override public Component getTitle() { return title; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 160; }
        @Override public int getHeight() { return 52; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, ProcessEntry recipe, IFocusGroup focuses) {
            int ix = 8;
            for (ItemStack in : recipe.itemInputs()) {
                builder.addSlot(RecipeIngredientRole.INPUT, ix, 12).addItemStack(in);
                ix += 20;
            }
            if (!recipe.fluidInput().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, ix, 12)
                        .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidInput())
                        .setFluidRenderer(1000, false, 16, 16);
            }

            int ox = 104;
            for (ItemStack out : recipe.itemOutputs()) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, ox, 12).addItemStack(out);
                ox += 20;
            }
            if (!recipe.fluidOutput().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, ox, 12)
                        .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidOutput())
                        .setFluidRenderer(1000, false, 16, 16);
            }
        }

        @Override
        public void draw(ProcessEntry recipe, IRecipeSlotsView view, GuiGraphics gg, double mouseX, double mouseY) {
            gg.fill(0, 0, getWidth(), getHeight(), 0xFF0F172A);
            gg.fill(0, 0, getWidth(), 1, 0xFF334155);
            gg.fill(0, getHeight() - 1, getWidth(), getHeight(), 0xFF334155);
            gg.drawString(Minecraft.getInstance().font, ">>>", 70, 16, 0xFF38BDF8, true);
            gg.drawString(Minecraft.getInstance().font, recipe.note(), 6, 38, 0xFFFACC15, false);
        }
    }
}
