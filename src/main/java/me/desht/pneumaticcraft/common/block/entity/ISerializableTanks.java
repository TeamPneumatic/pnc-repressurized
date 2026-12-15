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

package me.desht.pneumaticcraft.common.block.entity;

import me.desht.pneumaticcraft.common.util.PNCFluidTank;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import javax.annotation.Nonnull;
import java.util.Map;

/**
 * Represents a block entity which stores tank data that should be serialized to NBT when the block is saved, and onto
 * the dropped item stack when the block is broken.
 */
@FunctionalInterface
public interface ISerializableTanks {
    /**
     * Get a mapping of all tanks; this maps a data component (which must be for a {@link SimpleFluidContent})
     * to a PNC fluid tank object.
     *
     * @return a map of tag names to tanks
     */
    @Nonnull
    Map<DataComponentType<SimpleFluidContent>, PNCFluidTank> getSerializableTanks();

    default void deserializeTanks(ValueInput input) {
        getSerializableTanks().forEach((comp, tank) ->
                tank.setFluid(input.read(comp.toString(), FluidStack.OPTIONAL_CODEC).orElse(FluidStack.EMPTY))
        );
    }

    default void serializeTanks(ValueOutput output) {
        getSerializableTanks().forEach((comp, tank) -> {
            if (!tank.getFluid().isEmpty()) {
                output.store(comp.toString(), FluidStack.OPTIONAL_CODEC, tank.getFluid());
            }
        });
    }
}
