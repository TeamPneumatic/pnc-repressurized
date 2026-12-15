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

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public class PneumaticEnergyStorage extends SimpleEnergyHandler {
    public PneumaticEnergyStorage(int capacity) {
        super(capacity);
    }

    public void save(ValueOutput output) {
        output.putInt("Energy", energy);
    }

    public void load(ValueInput input) {
        energy = Math.max(0, input.getIntOr("Energy", 0));
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
