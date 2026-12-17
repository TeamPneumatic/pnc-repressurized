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

package me.desht.pneumaticcraft.common.tubemodules;

import me.desht.pneumaticcraft.api.PNCCapabilities;
import me.desht.pneumaticcraft.common.block.entity.tube.AdvancedPressureTubeBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import me.desht.pneumaticcraft.common.registry.ModItems;
import me.desht.pneumaticcraft.common.util.IOHelper;
import me.desht.pneumaticcraft.lib.PneumaticValues;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Optional;

public class ChargingModule extends AbstractTubeModule {
    private BlockEntity neighbourTE = null;

    public ChargingModule(Direction dir, PressureTubeBlockEntity pressureTube) {
        super(dir, pressureTube);
    }

    @Override
    public Item getItem() {
        return ModItems.CHARGING_MODULE.get();
    }

    @Override
    public void tickServer() {
        super.tickServer();

        if (pressureTube.nonNullLevel().isClientSide() || (pressureTube.nonNullLevel().getGameTime() & 0x7) != 0) return;

        getConnectedInventory().ifPresent(itemHandler -> {
            // times 8 because we only run every 8 ticks
            int advMul = pressureTube instanceof AdvancedPressureTubeBlockEntity ? 4 : 1;
            int transferLimit = 8 * PneumaticValues.CHARGING_STATION_CHARGE_RATE * (upgraded ? 10 : 1) * advMul;
            PNCCapabilities.getAirHandler(pressureTube).ifPresent(airHandler -> {
                for (int slot = 0; slot < itemHandler.size(); slot++) {
                    ItemStack chargedItem = IOHelper.getStack(itemHandler, slot);
                    if (chargedItem.getCount() != 1) continue;
                    // modify a copy and put it back: for most handlers getStack() is a copy anyway
                    ItemStack newItem = chargedItem.copy();
                    int index = slot;
                    PNCCapabilities.getAirHandler(newItem).ifPresent(airHandlerItem -> {
                        float itemPressure = airHandlerItem.getPressure();
                        float modulePressure = airHandler.getPressure();
                        float delta = Math.abs(modulePressure - itemPressure) / 2.0F;
                        int airInItem = airHandlerItem.getAir();
                        int airToItem = 0;
                        if (itemPressure > modulePressure + 0.01F && itemPressure > 0F) {
                            // move air from item to charger (tube)
                            airToItem = -Math.min(Math.min(transferLimit, airInItem), (int) (delta * airHandler.getVolume()));
                        } else if (itemPressure < modulePressure - 0.01F && itemPressure < airHandlerItem.maxPressure()) {
                            // move air from charger (tube) to item
                            float itemVolume = airHandlerItem.getVolume();
                            int maxAirInItem = (int) (airHandlerItem.maxPressure() * itemVolume);
                            airToItem = Math.min(Math.min(transferLimit, airHandler.getAir()), (int) (delta * itemVolume));
                            airToItem = Math.min(maxAirInItem - airInItem, airToItem);
                        }
                        if (airToItem == 0) return;
                        airHandlerItem.addAir(airToItem);
                        try (Transaction tx = Transaction.openRoot()) {
                            if (ItemAccess.forHandlerIndex(itemHandler, index).exchange(ItemResource.of(newItem), 1, tx) == 1) {
                                tx.commit();
                                airHandler.addAir(-airToItem);
                            }
                        }
                    });
                }
            });
        });
    }

    private Optional<ResourceHandler<ItemResource>> getConnectedInventory() {
        if (neighbourTE == null || neighbourTE.isRemoved()) {
            neighbourTE = pressureTube.nonNullLevel().getBlockEntity(pressureTube.getBlockPos().relative(dir));
        }
        return neighbourTE == null ? Optional.empty() : IOHelper.getInventoryForBlock(neighbourTE, dir.getOpposite());
    }
}
