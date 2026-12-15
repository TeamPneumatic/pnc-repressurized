package me.desht.pneumaticcraft.datagen;

import me.desht.pneumaticcraft.api.data.PneumaticCraftTags;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import me.desht.pneumaticcraft.common.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.*;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Optional;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class ModVillagerTradeProvider {
    public static final ResourceKey<TradeSet> PRESSURE_MECHANIC_LEVEL_1 = tradeSetKey("pressure_mechanic/level_1");
    public static final ResourceKey<TradeSet> PRESSURE_MECHANIC_LEVEL_2 = tradeSetKey("pressure_mechanic/level_2");
    public static final ResourceKey<TradeSet> PRESSURE_MECHANIC_LEVEL_3 = tradeSetKey("pressure_mechanic/level_3");
    public static final ResourceKey<TradeSet> PRESSURE_MECHANIC_LEVEL_4 = tradeSetKey("pressure_mechanic/level_4");
    public static final ResourceKey<TradeSet> PRESSURE_MECHANIC_LEVEL_5 = tradeSetKey("pressure_mechanic/level_5");

    public static final ResourceKey<VillagerTrade> PCB_BLUEPRINT = tradeKey(1, "pcb_blueprint");
    public static final ResourceKey<VillagerTrade> COMPRESSED_IRON_BLOCK = tradeKey(1, "compressed_iron_block");
    public static final ResourceKey<VillagerTrade> PRESSURE_TUBE = tradeKey(1, "pressure_tube");
    public static final ResourceKey<VillagerTrade> AIR_CANISTER = tradeKey(1, "air_canister");
    public static final ResourceKey<VillagerTrade> LOGISTICS_CORE = tradeKey(2, "logistics_core");
    public static final ResourceKey<VillagerTrade> TRANSISTOR = tradeKey(2, "transistor");
    public static final ResourceKey<VillagerTrade> CAPACITOR = tradeKey(2, "capacitor");
    public static final ResourceKey<VillagerTrade> TURBINE_BLADE = tradeKey(2, "turbine_blade");
    public static final ResourceKey<VillagerTrade> LOGISTICS_DRONE = tradeKey(3, "logistics_drone");
    public static final ResourceKey<VillagerTrade> HARVESTING_DRONE = tradeKey(3, "harvesting_drone");
    public static final ResourceKey<VillagerTrade> COLLECTOR_DRONE = tradeKey(3, "collector_drone");
    public static final ResourceKey<VillagerTrade> GUARD_DRONE = tradeKey(3, "guard_drone");
    public static final ResourceKey<VillagerTrade> PNEUMATIC_CYLINDER = tradeKey(3, "pneumatic_cylinder");
    public static final ResourceKey<VillagerTrade> GUN_AMMO = tradeKey(3, "gun_ammo");
    public static final ResourceKey<VillagerTrade> GUN_AMMO_FREEZING = tradeKey(4, "gun_ammo_freezing");
    public static final ResourceKey<VillagerTrade> GUN_AMMO_INCENDIARY = tradeKey(4, "gun_ammo_incendiary");
    public static final ResourceKey<VillagerTrade> GUN_AMMO_AP = tradeKey(4, "gun_ammo_ap");
    public static final ResourceKey<VillagerTrade> GUN_AMMO_WEIGHTED = tradeKey(4, "gun_ammo_weighted");
    public static final ResourceKey<VillagerTrade> GUN_AMMO_EXPLOSIVE = tradeKey(4, "gun_ammo_explosive");
    public static final ResourceKey<VillagerTrade> PROGRAMMING_PUZZLE = tradeKey(4, "programming_puzzle");
    public static final ResourceKey<VillagerTrade> NUKE_VIRUS = tradeKey(5, "nuke_virus");
    public static final ResourceKey<VillagerTrade> STOP_WORM = tradeKey(5, "stop_worm");
    public static final ResourceKey<VillagerTrade> PRINTED_CIRCUIT_BOARD = tradeKey(5, "printed_circuit_board");
    public static final ResourceKey<VillagerTrade> MICROMISSILES = tradeKey(5, "micromissiles");
    public static final ResourceKey<VillagerTrade> DRONE = tradeKey(5, "drone");

    public static void bootstrapTradeSets(BootstrapContext<TradeSet> ctx) {
        TradeSets.register(ctx, PRESSURE_MECHANIC_LEVEL_1, PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_1);
        TradeSets.register(ctx, PRESSURE_MECHANIC_LEVEL_2, PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_2);
        TradeSets.register(ctx, PRESSURE_MECHANIC_LEVEL_3, PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_3);
        TradeSets.register(ctx, PRESSURE_MECHANIC_LEVEL_4, PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_4);
        TradeSets.register(ctx, PRESSURE_MECHANIC_LEVEL_5, PneumaticCraftTags.VillagerTrades.PRESSURE_MECHANIC_LEVEL_5);
    }

    public static void bootstrapTrades(BootstrapContext<VillagerTrade> ctx) {
        // Level 1
        VillagerTrades.register(ctx, PCB_BLUEPRINT, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 19)),
                new ItemStackTemplate(ModItems.PCB_BLUEPRINT.asItem()),
                4,
                10
        ));
        VillagerTrades.register(ctx, COMPRESSED_IRON_BLOCK, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(7, 11)),
                new ItemStackTemplate(ModBlocks.COMPRESSED_IRON_BLOCK.asItem()),
                16,
                4
        ));
        VillagerTrades.register(ctx, PRESSURE_TUBE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(1, 2)),
                new ItemStackTemplate(ModBlocks.PRESSURE_TUBE.asItem(), 8),
                16,
                2
        ));
        VillagerTrades.register(ctx, AIR_CANISTER, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(3, 12)),
                new ItemStackTemplate(ModItems.AIR_CANISTER.asItem()),
                16,
                4
        ));

        // Level 2
        VillagerTrades.register(ctx, LOGISTICS_CORE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(2, 6)),
                new ItemStackTemplate(ModItems.LOGISTICS_CORE.asItem(), 4),
                16,
                4
        ));
        VillagerTrades.register(ctx, TRANSISTOR, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(3, 4)),
                new ItemStackTemplate(ModItems.TRANSISTOR.asItem(), 2),
                16,
                6
        ));
        VillagerTrades.register(ctx, CAPACITOR, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(3, 4)),
                new ItemStackTemplate(ModItems.CAPACITOR.asItem(), 2),
                16,
                6
        ));
        VillagerTrades.register(ctx, TURBINE_BLADE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(3, 4)),
                new ItemStackTemplate(ModItems.TURBINE_BLADE.asItem(), 3),
                16,
                4
        ));

        // Level 3
        VillagerTrades.register(ctx, LOGISTICS_DRONE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.LOGISTICS_DRONE.asItem()),
                4,
                15
        ));
        VillagerTrades.register(ctx, HARVESTING_DRONE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.HARVESTING_DRONE.asItem()),
                4,
                15
        ));
        VillagerTrades.register(ctx, COLLECTOR_DRONE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.COLLECTOR_DRONE.asItem()),
                4,
                15
        ));
        VillagerTrades.register(ctx, GUARD_DRONE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUARD_DRONE.asItem()),
                4,
                15
        ));
        VillagerTrades.register(ctx, PNEUMATIC_CYLINDER, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(6, 12)),
                new ItemStackTemplate(ModItems.PNEUMATIC_CYLINDER.asItem()),
                16,
                10
        ));
        VillagerTrades.register(ctx, GUN_AMMO, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(8, 16)),
                new ItemStackTemplate(ModItems.GUN_AMMO.asItem()),
                12,
                10
        ));

        // Level 4
        VillagerTrades.register(ctx, GUN_AMMO_FREEZING, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUN_AMMO_FREEZING.asItem()),
                6,
                12
        ));
        VillagerTrades.register(ctx, GUN_AMMO_INCENDIARY, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUN_AMMO_INCENDIARY.asItem()),
                6,
                12
        ));
        VillagerTrades.register(ctx, GUN_AMMO_AP, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUN_AMMO_AP.asItem()),
                6,
                12
        ));
        VillagerTrades.register(ctx, GUN_AMMO_EXPLOSIVE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUN_AMMO_EXPLOSIVE.asItem()),
                6,
                12
        ));
        VillagerTrades.register(ctx, GUN_AMMO_WEIGHTED, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(10, 20)),
                new ItemStackTemplate(ModItems.GUN_AMMO_WEIGHTED.asItem()),
                6,
                12
        ));
        VillagerTrades.register(ctx, PROGRAMMING_PUZZLE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(25, 40)),
                new ItemStackTemplate(ModItems.PROGRAMMING_PUZZLE.asItem(), 16),
                8,
                15
        ));

        // Level 5
        VillagerTrades.register(ctx, NUKE_VIRUS, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(11, 25)),
                new ItemStackTemplate(ModItems.NUKE_VIRUS.asItem()),
                2,
                10
        ));
        VillagerTrades.register(ctx, STOP_WORM, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(11, 25)),
                new ItemStackTemplate(ModItems.STOP_WORM.asItem()),
                2,
                10
        ));
        VillagerTrades.register(ctx, PRINTED_CIRCUIT_BOARD, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(25, 40)),
                new ItemStackTemplate(ModItems.STOP_WORM.asItem()),
                6,
                15
        ));
        VillagerTrades.register(ctx, MICROMISSILES, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(15, 35)),
                new ItemStackTemplate(ModItems.MICROMISSILES.asItem()),
                30,
                15
        ));
        VillagerTrades.register(ctx, DRONE, makePNCTrade(
                new TradeCost(Items.EMERALD, UniformGenerator.between(30, 40)),
                new ItemStackTemplate(ModItems.DRONE.asItem()),
                4,
                15
        ));
    }

    private static VillagerTrade makePNCTrade(TradeCost cost, ItemStackTemplate given, int maxUses, int xp) {
        return new VillagerTrade(cost, given, maxUses, xp, 0.05F, Optional.empty(), List.of());
    }

    private static ResourceKey<TradeSet> tradeSetKey(String path) {
        return ResourceKey.create(Registries.TRADE_SET, RL(path));
    }

    private static ResourceKey<VillagerTrade> tradeKey(int level, String path) {
        return ResourceKey.create(Registries.VILLAGER_TRADE, RL("pressure_mechanic/" + level + "/" + path));
    }
}
