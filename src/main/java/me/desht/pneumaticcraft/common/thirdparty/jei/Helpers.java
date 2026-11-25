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

import me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftScreen;
import me.desht.pneumaticcraft.lib.Textures;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGuiProperties;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

class Helpers {
    static IDrawable makeTankOverlay(int height) {
        return JEIPlugin.jeiHelpers.getGuiHelper()
                .drawableBuilder(Textures.WIDGET_TANK, 0, 64 - height, 16, height)
                .setTextureSize(16, 64).build();
    }

    static List<FluidStack> fluidStacks(SizedFluidIngredient ingredient) {
        return ingredient.ingredient().fluids().stream()
                .map(fluid -> new FluidStack(fluid, ingredient.amount()))
                .toList();
    }

    static List<ItemStack> itemStacks(SizedIngredient ingredient) {
        return ingredient.ingredient().items()
                .map(item -> new ItemStack(item, ingredient.count()))
                .toList();
    }

    static IGuiProperties getGuiProperties(AbstractPneumaticCraftScreen gui) {
        return gui.width == 0 || gui.height == 0 ? null : new GuiProps(gui);
    }

    private record GuiProps(AbstractPneumaticCraftScreen gui) implements IGuiProperties {
        @Override
        public Class<? extends Screen> screenClass() {
            return gui.getClass();
        }

        @Override
        public int guiLeft() {
            return gui.guiLeft;
        }

        @Override
        public int guiTop() {
            return gui.guiTop;
        }

        @Override
        public int guiXSize() {
            return gui.xSize;
        }

        @Override
        public int guiYSize() {
            return gui.ySize;
        }

        @Override
        public int screenWidth() {
            return gui.width;
        }

        @Override
        public int screenHeight() {
            return gui.height;
        }
    }
}
