package me.desht.pneumaticcraft.datagen;

import me.desht.pneumaticcraft.api.PneumaticRegistry;
import me.desht.pneumaticcraft.api.data.PneumaticCraftTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.concurrent.CompletableFuture;

public class ModVillagerTradeTagsProvider extends KeyTagProvider<VillagerTrade> {
    protected ModVillagerTradeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.VILLAGER_TRADE, lookupProvider, PneumaticRegistry.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_1).add(
                ModVillagerTradeProvider.PCB_BLUEPRINT,
                ModVillagerTradeProvider.COMPRESSED_IRON_BLOCK,
                ModVillagerTradeProvider.PRESSURE_TUBE,
                ModVillagerTradeProvider.AIR_CANISTER
        );
        tag(PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_2).add(
                ModVillagerTradeProvider.LOGISTICS_CORE,
                ModVillagerTradeProvider.TRANSISTOR,
                ModVillagerTradeProvider.CAPACITOR,
                ModVillagerTradeProvider.TURBINE_BLADE
        );
        tag(PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_3).add(
                ModVillagerTradeProvider.LOGISTICS_DRONE,
                ModVillagerTradeProvider.COLLECTOR_DRONE,
                ModVillagerTradeProvider.HARVESTING_DRONE,
                ModVillagerTradeProvider.GUARD_DRONE,
                ModVillagerTradeProvider.PNEUMATIC_CYLINDER,
                ModVillagerTradeProvider.GUN_AMMO
        );
        tag(PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_4).add(
                ModVillagerTradeProvider.GUN_AMMO_FREEZING,
                ModVillagerTradeProvider.GUN_AMMO_INCENDIARY,
                ModVillagerTradeProvider.GUN_AMMO_AP,
                ModVillagerTradeProvider.GUN_AMMO_WEIGHTED,
                ModVillagerTradeProvider.GUN_AMMO_EXPLOSIVE,
                ModVillagerTradeProvider.PROGRAMMING_PUZZLE
        );
        tag(PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_5).add(
                ModVillagerTradeProvider.NUKE_VIRUS,
                ModVillagerTradeProvider.STOP_WORM,
                ModVillagerTradeProvider.PRINTED_CIRCUIT_BOARD,
                ModVillagerTradeProvider.DRONE,
                ModVillagerTradeProvider.MICROMISSILES
        );
    }
}
