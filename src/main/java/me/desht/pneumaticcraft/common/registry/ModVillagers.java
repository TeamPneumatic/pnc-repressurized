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

package me.desht.pneumaticcraft.common.registry;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.datagen.ModVillagerTradeProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class ModVillagers {
    public static final DeferredRegister<PoiType> POI
            = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, Names.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS
            = DeferredRegister.create(Registries.VILLAGER_PROFESSION, Names.MOD_ID);

    public static final DeferredHolder<PoiType, PoiType> MECHANIC_POI
            = POI.register("mechanic", () -> new PoiType(getAllStates(ModBlocks.CHARGING_STATION.get()), 1, 1));
    public static final Supplier<VillagerProfession> MECHANIC
            = registerProfession("mechanic", ModVillagers.MECHANIC_POI, ModSounds.SHORT_HISS);

    @SuppressWarnings("SameParameterValue")
    private static Supplier<VillagerProfession> registerProfession(String name, DeferredHolder<PoiType, PoiType> poiType, Supplier<SoundEvent> sound) {
        return PROFESSIONS.register(name, () -> register(RL(name), poiType, sound.get()));
    }

    private static VillagerProfession register(Identifier name, DeferredHolder<PoiType, PoiType> poi, SoundEvent sound) {
        ResourceKey<PoiType> poiName = Objects.requireNonNull(poi.getKey());
        // same translation key as in 1.21.1
        Component displayName = Component.translatable("entity.minecraft.villager." + name.getNamespace() + "." + name.getPath());
        Int2ObjectOpenHashMap<ResourceKey<TradeSet>> tradeSets = Util.make(new Int2ObjectOpenHashMap<>(), map -> {
            map.put(1, ModVillagerTradeProvider.PRESSURE_MECHANIC_LEVEL_1);
            map.put(2, ModVillagerTradeProvider.PRESSURE_MECHANIC_LEVEL_2);
            map.put(3, ModVillagerTradeProvider.PRESSURE_MECHANIC_LEVEL_3);
            map.put(4, ModVillagerTradeProvider.PRESSURE_MECHANIC_LEVEL_4);
            map.put(5, ModVillagerTradeProvider.PRESSURE_MECHANIC_LEVEL_5);
        });

        return new VillagerProfession(
                displayName, holder -> holder.is(poiName), holder -> holder.is(poiName),
                ImmutableSet.of(), ImmutableSet.of(), sound, tradeSets
        );
    }

    private static Set<BlockState> getAllStates(Block block) {
        return ImmutableSet.copyOf(block.getStateDefinition().getPossibleStates());
    }
}
