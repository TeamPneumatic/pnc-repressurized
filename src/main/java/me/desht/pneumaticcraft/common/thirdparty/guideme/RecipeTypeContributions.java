package me.desht.pneumaticcraft.common.thirdparty.guideme;

import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.document.LytSize;
import guideme.document.block.*;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.document.interaction.GuideTooltip;
import guideme.document.interaction.InteractiveElement;
import guideme.document.interaction.TextTooltip;
import guideme.render.GuiAssets;
import guideme.render.RenderContext;
import me.desht.pneumaticcraft.api.crafting.recipe.AmadronRecipe;
import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe;
import me.desht.pneumaticcraft.api.crafting.recipe.PressureChamberRecipe;
import me.desht.pneumaticcraft.api.crafting.recipe.ThermoPlantRecipe;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.common.item.AssemblyProgramItem;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import me.desht.pneumaticcraft.common.registry.ModItems;
import me.desht.pneumaticcraft.common.registry.ModRecipeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

import static me.desht.pneumaticcraft.api.crafting.TemperatureRange.TemperatureScale.CELSIUS;
import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class RecipeTypeContributions implements RecipeTypeMappingSupplier {
    @Override
    public void collect(RecipeTypeMappings mappings) {
        mappings.add(ModRecipeTypes.PRESSURE_CHAMBER.get(), RecipeTypeContributions::pressureChamber);
        mappings.add(ModRecipeTypes.THERMO_PLANT.get(), RecipeTypeContributions::thermoPlant);
        mappings.add(ModRecipeTypes.ASSEMBLY_DRILL.get(), RecipeTypeContributions::assemblyLaser);
        mappings.add(ModRecipeTypes.ASSEMBLY_LASER.get(), RecipeTypeContributions::assemblyDrill);
        mappings.add(ModRecipeTypes.AMADRON.get(), RecipeTypeContributions::amadron);
    }

    private static @Nullable LytBlock assemblyLaser(RecipeHolder<AssemblyRecipe> holder) {
        return assembly(holder, ModItems.ASSEMBLY_PROGRAM_LASER.get());
    }

    private static @Nullable LytBlock assemblyDrill(RecipeHolder<AssemblyRecipe> holder) {
        return assembly(holder, ModItems.ASSEMBLY_PROGRAM_DRILL.get());
    }

    private static @Nullable LytBlock assembly(RecipeHolder<AssemblyRecipe> holder, AssemblyProgramItem programItem) {
        var recipe = holder.value();

        var inputSlot = createComposite(recipe.getInput().ingredient().getValues().stream()
                .map(i -> new ItemStack(i.value(), recipe.getInputAmount()))
                .toList()
        );

        LytHBox rightBox = new LytHBox();
        rightBox.setMarginLeft(10);
        rightBox.append(LytParagraph.of(ChatFormatting.DARK_GRAY + programItem.getDefaultInstance().getHoverName().getString()));
        rightBox.append(new LytSlot(programItem.getDefaultInstance()));

        return LytStandardRecipeBox.builder()
                .icon(ModBlocks.ASSEMBLY_CONTROLLER)
                .title(ModBlocks.ASSEMBLY_CONTROLLER.asItem().getDefaultInstance().getItemName().getString())
                .input(inputSlot)
                .output(ItemStackTemplate.fromNonEmptyStack(recipe.getOutput()))
                .addRight(rightBox)
                .build(holder);
    }

    private static @Nullable LytBlock pressureChamber(RecipeHolder<PressureChamberRecipe> holder) {
        List<SlotDisplay> inputs = ClientUtils.getOptionalClientLevel().map(level ->
                holder.value().getInputsForDisplay(level.registryAccess()).stream()
                        .filter(l -> !l.isEmpty())
                        .map(RecipeTypeContributions::createComposite).toList()
        ).orElse(List.of());

        var outputs = holder.value().getOutputs().stream()
                .map(ItemStackTemplate::fromNonEmptyStack)
                .toList();
        String label = I18n.get("pneumaticcraft.gui.tooltip.pressure", holder.value().getPressure());

        return LytStandardRecipeBox.builder()
                .icon(ModBlocks.PRESSURE_CHAMBER_VALVE)
                .title("Pressure Chamber")
                .input(LytSlotGrid.rowFromDisplays(inputs, false))
                .output(LytSlotGrid.rowFromStacks(outputs, false))
                .addBottom(LytParagraph.of(ChatFormatting.DARK_GRAY + label))
                .build(holder);
    }

    private static @Nullable LytBlock thermoPlant(RecipeHolder<ThermoPlantRecipe> holder) {
        var recipe = holder.value();
        var b = LytStandardRecipeBox.builder()
                .icon(ModBlocks.THERMOPNEUMATIC_PROCESSING_PLANT)
                .title(ModBlocks.THERMOPNEUMATIC_PROCESSING_PLANT.asItem().getDefaultInstance().getItemName().getString());

        if (recipe.getRequiredPressure() > 0f) {
            String label = I18n.get("pneumaticcraft.gui.tooltip.pressure", recipe.getRequiredPressure());
            b.addBottom(LytParagraph.of(ChatFormatting.DARK_GRAY + label));
        }
        if (recipe.getOperatingTemperature().hasMin() || recipe.getOperatingTemperature().hasMax()) {
            String label = I18n.get("pneumaticcraft.gui.misc.requiredTemperatureString", recipe.getOperatingTemperature().asString(CELSIUS));
            b.addBottom(LytParagraph.of(ChatFormatting.DARK_GRAY + label));
        }

        var custom = new LytHBox();
        custom.setGap(2);
        custom.setAlignItems(AlignItems.CENTER);
        custom.setWrap(false);

        recipe.getInputItem().ifPresent(s -> custom.append(new LytSlot(s)));
        recipe.getInputFluid().ifPresent(si -> {
            // TODO support fluidstack list
            FluidStack fs = new FluidStack(si.ingredient().fluids().getFirst(), si.amount());
            custom.append(new FluidSlot(fs));
        });

        custom.append(new LytGuiSprite(GuiAssets.ARROW, new LytSize(24, 17)));

        if (!recipe.getOutputItem().isEmpty()) {
            custom.append(new LytSlot(recipe.getOutputItem()));
        }
        if (!recipe.getOutputFluid().isEmpty()) {
            custom.append(new FluidSlot(recipe.getOutputFluid()));
        }

        b.customBody(custom);

        return b.build(holder);
    }

    private static @Nullable LytBlock amadron(RecipeHolder<AmadronRecipe> holder) {
        var recipe = holder.value();

        var b = LytStandardRecipeBox.builder()
                .icon(ModItems.AMADRON_TABLET)
                .title(ModItems.AMADRON_TABLET.asItem().getDefaultInstance().getHoverName().getString());

        var custom = new LytHBox();
        custom.setGap(2);
        custom.setAlignItems(AlignItems.CENTER);
        custom.setWrap(false);

        recipe.getInput().accept(
                item -> custom.append(new LytSlot(item)),
                fluid -> custom.append(new FluidSlot(fluid))
        );
        custom.append(new LytGuiSprite(GuiAssets.ARROW, new LytSize(24, 17)));
        recipe.getOutput().accept(
                item -> custom.append(new LytSlot(item)),
                fluid -> custom.append(new FluidSlot(fluid))
        );

        b.customBody(custom);

        return b.build(holder);
    }

    private static SlotDisplay createComposite(List<ItemStack> l) {
        var list = l.stream()
                .map(i -> {
                    ItemStackTemplate template = ItemStackTemplate.fromNonEmptyStack(i);
                    return (SlotDisplay) new SlotDisplay.ItemStackSlotDisplay(template);
                })
                .toList();
        return new SlotDisplay.Composite(list);
    }

    static class FluidSlot extends LytSlotGrid implements InteractiveElement {
        private final FluidStack fluidStack;

        public FluidSlot(FluidStack fluidStack) {
            super(1, 1);
            this.fluidStack = fluidStack;
        }

        @Override
        public void render(RenderContext context) {
            context.renderFluid(fluidStack, bounds.x(), bounds.y(), bounds.width(), bounds.height());
        }

        @Override
        public Optional<GuideTooltip> getTooltip(float x, float y) {
            Component c = xlate("pneumaticcraft.message.misc.fluidmB", fluidStack.getAmount())
                    .append(" ")
                    .append(fluidStack.getHoverName());
            return Optional.of(new TextTooltip(c));
        }
    }
}
