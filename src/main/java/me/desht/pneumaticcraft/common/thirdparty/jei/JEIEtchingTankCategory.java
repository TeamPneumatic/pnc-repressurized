/*
 * This file is part of pnc-repressurized.
 *
 *     pnc-repressurized is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     pnc-repressurized is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with pnc-repressurized.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.desht.pneumaticcraft.common.thirdparty.jei;

import me.desht.pneumaticcraft.common.block.entity.processing.UVLightBoxBlockEntity;
import me.desht.pneumaticcraft.common.item.EmptyPCBItem;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import me.desht.pneumaticcraft.lib.Textures;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.ArrayList;
import java.util.List;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class JEIEtchingTankCategory extends AbstractPNCCategory<JEIEtchingTankCategory.EtchingTankRecipe> {
    private final IDrawableAnimated progressBar;

    JEIEtchingTankCategory() {
        super(RecipeTypes.ETCHING_TANK,
                xlate(ModBlocks.ETCHING_TANK.get().getDescriptionId()),
                guiHelper().createDrawable(Textures.GUI_JEI_ETCHING_TANK, 0, 0, 83, 42),
                guiHelper().createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.ETCHING_TANK.get()))
        );
        IDrawableStatic d = guiHelper().createDrawable(Textures.GUI_JEI_ETCHING_TANK, 83, 0, 42, 42);
        progressBar = guiHelper().createAnimatedDrawable(d, 60, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EtchingTankRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 13)
                .addIngredients(VanillaTypes.ITEM_STACK, recipe.input);
        builder.addSlot(RecipeIngredientRole.INPUT, 26, 13)
                .addIngredients(NeoForgeTypes.FLUID_STACK, List.of(recipe.etchingFluid().copyWithAmount(FluidType.BUCKET_VOLUME)));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 66, 1)
                .add(recipe.output);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 66, 25)
                .add(recipe.failed);
    }

    @Override
    public void draw(EtchingTankRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        super.draw(recipe, recipeSlotsView, graphics, mouseX, mouseY);

        progressBar.draw(graphics, 20, 0);
    }

    static List<EtchingTankRecipe> getAllRecipes() {
        List<EtchingTankRecipe> recipes = new ArrayList<>();

        List<Item> pcbs = BuiltInRegistries.ITEM.stream().filter(i -> i instanceof EmptyPCBItem).toList();



        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof EmptyPCBItem emptyPCBItem) {
                List<ItemStack> inputs = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    inputs.add(new ItemStack(emptyPCBItem));
                    UVLightBoxBlockEntity.setExposureProgress(inputs.getLast(), 25 + 25 * i);
                }
                recipes.add(new EtchingTankRecipe(
                        inputs,
                        emptyPCBItem.getSuccessItem(),
                        emptyPCBItem.getFailedItem(),
                        EmptyPCBItem.getEtchingFluid())
                );
            }
        }
        return recipes;
    }

    // pseudo-recipe
    public record EtchingTankRecipe(List<ItemStack> input, ItemStack output, ItemStack failed, FluidStack etchingFluid) {
    }
}
