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

import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe;
import me.desht.pneumaticcraft.api.crafting.recipe.AssemblyRecipe.AssemblyProgramType;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.api.upgrade.PNCUpgrade;
import me.desht.pneumaticcraft.common.amadron.ShoppingBasket;
import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import me.desht.pneumaticcraft.common.drone.progwidgets.SavedDroneProgram;
import me.desht.pneumaticcraft.common.entity.drone.*;
import me.desht.pneumaticcraft.common.fluid.FluidPlastic;
import me.desht.pneumaticcraft.common.item.*;
import me.desht.pneumaticcraft.common.item.DrillBitItem.DrillBitType;
import me.desht.pneumaticcraft.common.item.NetworkComponentItem.NetworkComponentType;
import me.desht.pneumaticcraft.common.item.logistics.*;
import me.desht.pneumaticcraft.common.item.minigun.*;
import me.desht.pneumaticcraft.common.remote.SavedRemoteLayout;
import me.desht.pneumaticcraft.common.semiblock.SemiblockItem;
import me.desht.pneumaticcraft.common.tubemodules.*;
import me.desht.pneumaticcraft.common.upgrades.BuiltinUpgrade;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Names.MOD_ID);

    public static final DeferredItem<Item> COMPRESSED_IRON_INGOT = ITEMS.registerSimpleItem("ingot_iron_compressed");
    public static final DeferredItem<Item> PRESSURE_GAUGE = ITEMS.registerSimpleItem("pressure_gauge");
    public static final DeferredItem<Item> STONE_BASE = ITEMS.registerSimpleItem("stone_base");
    public static final DeferredItem<Item> CANNON_BARREL = ITEMS.registerSimpleItem("cannon_barrel");
    public static final DeferredItem<Item> TURBINE_BLADE = ITEMS.registerSimpleItem("turbine_blade");
    public static final DeferredItem<Item> PLASTIC = ITEMS.registerSimpleItem("plastic");
    public static final DeferredItem<Item> PNEUMATIC_CYLINDER = ITEMS.registerSimpleItem("pneumatic_cylinder");
    public static final DeferredItem<Item> TURBINE_ROTOR = ITEMS.registerSimpleItem("turbine_rotor");
    public static final DeferredItem<Item> PCB_BLUEPRINT = ITEMS.registerSimpleItem("pcb_blueprint");
    public static final DeferredItem<Item> TRANSISTOR = ITEMS.registerSimpleItem("transistor");
    public static final DeferredItem<Item> CAPACITOR = ITEMS.registerSimpleItem("capacitor");
    public static final DeferredItem<Item> PRINTED_CIRCUIT_BOARD = ITEMS.registerSimpleItem("printed_circuit_board");
    public static final DeferredItem<Item> SOLAR_WAFER = ITEMS.registerSimpleItem("solar_wafer");
    public static final DeferredItem<Item> SOLAR_CELL = ITEMS.registerSimpleItem("solar_cell");
    public static final DeferredItem<Item> STOP_WORM = ITEMS.registerSimpleItem("stop_worm");
    public static final DeferredItem<Item> NUKE_VIRUS = ITEMS.registerSimpleItem("nuke_virus");
    public static final DeferredItem<Item> COMPRESSED_IRON_GEAR = ITEMS.registerSimpleItem("compressed_iron_gear");
    public static final DeferredItem<Item> PROGRAMMING_PUZZLE = ITEMS.registerSimpleItem("programming_puzzle");
    public static final DeferredItem<Item> MODULE_EXPANSION_CARD = ITEMS.registerSimpleItem("module_expansion_card");
    public static final DeferredItem<Item> LOGISTICS_CORE = ITEMS.registerSimpleItem("logistics_core");
    public static final DeferredItem<Item> UPGRADE_MATRIX = ITEMS.registerSimpleItem("upgrade_matrix");
    public static final DeferredItem<Item> WHEAT_FLOUR = ITEMS.registerSimpleItem("wheat_flour");
    public static final DeferredItem<Item> SOURDOUGH = ITEMS.registerSimpleItem("sourdough");
    public static final DeferredItem<Item> SPAWNER_CORE_SHELL = ITEMS.registerSimpleItem("spawner_core_shell");
    public static final DeferredItem<Item> REINFORCED_CHEST_KIT = ITEMS.registerItem("reinforced_chest_kit", AbstractChestUpgradeKitItem.Reinforced::new);
    public static final DeferredItem<Item> SMART_CHEST_KIT = ITEMS.registerItem("smart_chest_kit", AbstractChestUpgradeKitItem.Smart::new);
    public static final DeferredItem<Item> RAW_SALMON_TEMPURA = ITEMS.registerSimpleItem("raw_salmon_tempura");
    public static final DeferredItem<Item> UNASSEMBLED_NETHERITE_DRILL_BIT = ITEMS.registerSimpleItem("unassembled_netherite_drill_bit");
    public static final DeferredItem<Item> COPPER_NUGGET = ITEMS.registerSimpleItem("copper_nugget");
    public static final DeferredItem<Item> UNASSEMBLED_REINFORCED_PRESSURE_CHAMBER_VALVE = ITEMS.registerSimpleItem("unassembled_reinforced_pressure_chamber_valve");

    public static final DeferredItem<Item> SOURDOUGH_BREAD = registerFood("sourdough_bread", ModFoods.SOURDOUGH);
    public static final DeferredItem<Item> CHIPS = registerFood("chips", ModFoods.CHIPS);
    public static final DeferredItem<Item> COD_N_CHIPS = registerFood("cod_n_chips", ModFoods.COD_N_CHIPS);
    public static final DeferredItem<Item> SALMON_TEMPURA = registerFood("salmon_tempura", ModFoods.SALMON_TEMPURA);

    public static final DeferredItem<GPSToolItem> GPS_TOOL = ITEMS.registerItem("gps_tool", GPSToolItem::new);
    public static final DeferredItem<GPSAreaToolItem> GPS_AREA_TOOL = ITEMS.registerItem("gps_area_tool",
            GPSAreaToolItem::new, props -> props
                    .component(ModDataComponents.SAVED_DRONE_PROGRAM, SavedDroneProgram.EMPTY)
                    .component(ModDataComponents.GPS_AREA_TOOL_INDEX, 0));
    public static final DeferredItem<RemoteItem> REMOTE = ITEMS.registerItem("remote",
            RemoteItem::new, props -> props.stacksTo(1).component(ModDataComponents.REMOTE_LAYOUT, SavedRemoteLayout.EMPTY));
    public static final DeferredItem<SeismicSensorItem> SEISMIC_SENSOR = ITEMS.registerItem("seismic_sensor",
            SeismicSensorItem::new, props -> props.stacksTo(1));
    public static final DeferredItem<MicromissilesItem> MICROMISSILES = ITEMS.registerItem("micromissiles",
            MicromissilesItem::new, props -> props
                    .stacksTo(1)
                    .durability(100)
                    .repairable(Items.TNT)
                    .component(ModDataComponents.MICROMISSILE_SETTINGS, MicromissilesItem.Settings.DEFAULT));
    public static final DeferredItem<MemoryStickItem> MEMORY_STICK = ITEMS.registerItem("memory_stick",
            MemoryStickItem::new, props -> props
                    .stacksTo(1)
                    .component(ModDataComponents.ABSORB_ORBS, false)
                    .component(ModDataComponents.STORED_FLUID, SimpleFluidContent.EMPTY));
    public static final DeferredItem<TagFilterItem> TAG_FILTER = ITEMS.registerItem("tag_filter",
            TagFilterItem::new, props -> props.stacksTo(1).component(ModDataComponents.TAG_FILTER_KEYS, List.of()));
    public static final DeferredItem<ClassifyFilterItem> CLASSIFY_FILTER = ITEMS.registerItem("classify_filter",
            ClassifyFilterItem::new, props -> props.component(ModDataComponents.CLASSIFY_FILTER_SETTINGS, ClassifyFilterItem.FilterSettings.NONE));
    public static final DeferredItem<GlycerolItem> GLYCEROL = ITEMS.registerItem("glycerol", GlycerolItem::new);
    public static final DeferredItem<BandageItem> BANDAGE = ITEMS.registerItem("bandage",
            BandageItem::new, props -> props.stacksTo(16));
    public static final DeferredItem<SpawnerCoreItem> SPAWNER_CORE = ITEMS.registerItem("spawner_core",
            SpawnerCoreItem::new, props -> props.component(ModDataComponents.SPAWNER_CORE_STATS, SpawnerCoreItem.SpawnerCoreStats.EMPTY));

    public static final DeferredItem<AirCanisterItem> AIR_CANISTER = registerCanister("air_canister",
            AirCanisterItem.CanisterType.BASIC);
    public static final DeferredItem<AirCanisterItem> AIR_CANISTER_ARRAY = registerCanister("air_canister_array",
            AirCanisterItem.CanisterType.BASIC_ARRAY);
    public static final DeferredItem<AirCanisterItem> REINFORCED_AIR_CANISTER = registerCanister("reinforced_air_canister",
            AirCanisterItem.CanisterType.REINFORCED);
    public static final DeferredItem<AirCanisterItem> REINFORCED_AIR_CANISTER_ARRAY = registerCanister("reinforced_air_canister_array",
            AirCanisterItem.CanisterType.REINFORCED_ARRAY);
    public static final DeferredItem<VortexCannonItem> VORTEX_CANNON = ITEMS.registerItem("vortex_cannon",
            VortexCannonItem::new, ModItems::pressurizableToolProps);
    public static final DeferredItem<PneumaticWrenchItem> PNEUMATIC_WRENCH = ITEMS.registerItem("pneumatic_wrench",
            PneumaticWrenchItem::new, ModItems::pressurizableToolProps);
    public static final DeferredItem<ManometerItem> MANOMETER = ITEMS.registerItem("manometer",
            ManometerItem::new, ModItems::pressurizableToolProps);
    public static final DeferredItem<LogisticsConfiguratorItem> LOGISTICS_CONFIGURATOR = ITEMS.registerItem("logistics_configurator",
            LogisticsConfiguratorItem::new, ModItems::pressurizableToolProps);
    public static final DeferredItem<AmadronTabletItem> AMADRON_TABLET = ITEMS.registerItem("amadron_tablet",
            AmadronTabletItem::new, props -> pressurizableToolProps(props)
                    .component(ModDataComponents.AMADRON_SHOPPING_BASKET, ShoppingBasket.empty()));
    public static final DeferredItem<MinigunItem> MINIGUN = ITEMS.registerItem("minigun",
            MinigunItem::new, props -> pressurizableToolProps(props)
                    .component(ModDataComponents.MINIGUN_LOCKED_SLOT, MinigunItem.NOT_LOCKED));
    public static final DeferredItem<CamoApplicatorItem> CAMO_APPLICATOR = ITEMS.registerItem("camo_applicator",
            CamoApplicatorItem::new, ModItems::pressurizableToolProps);
    public static final DeferredItem<JackHammerItem> JACKHAMMER = ITEMS.registerItem("jackhammer",
            JackHammerItem::new, props -> pressurizableToolProps(props)
                    .component(ModDataComponents.JACKHAMMER_DIG_MODE, JackHammerItem.DigMode.MODE_1X1)
                    .component(ModDataComponents.JACKHAMMER_DRILL_BIT, ItemContainerContents.EMPTY)
                    .component(ModDataComponents.JACKHAMMER_SPEED_CAPPED, false));

    public static final DeferredItem<Item> COMPRESSED_IRON_HELMET = ITEMS.registerItem("compressed_iron_helmet",
            CompressedIronArmorItem::new, props -> props.humanoidArmor(ModArmorMaterials.COMPRESSED_IRON, ArmorType.HELMET));
    public static final DeferredItem<Item> COMPRESSED_IRON_CHESTPLATE = ITEMS.registerItem("compressed_iron_chestplate",
            CompressedIronArmorItem::new, props -> props.humanoidArmor(ModArmorMaterials.COMPRESSED_IRON, ArmorType.CHESTPLATE));
    public static final DeferredItem<Item> COMPRESSED_IRON_LEGGINGS = ITEMS.registerItem("compressed_iron_leggings",
            CompressedIronArmorItem::new, props -> props.humanoidArmor(ModArmorMaterials.COMPRESSED_IRON, ArmorType.LEGGINGS));
    public static final DeferredItem<Item> COMPRESSED_IRON_BOOTS = ITEMS.registerItem("compressed_iron_boots",
            CompressedIronArmorItem::new, props -> props.humanoidArmor(ModArmorMaterials.COMPRESSED_IRON, ArmorType.BOOTS));

    public static final DeferredItem<PneumaticArmorItem> PNEUMATIC_HELMET = registerPneumaticArmor("pneumatic_helmet",
            ArmorType.HELMET);
    public static final DeferredItem<PneumaticArmorItem> PNEUMATIC_CHESTPLATE = registerPneumaticArmor("pneumatic_chestplate",
            ArmorType.CHESTPLATE);
    public static final DeferredItem<PneumaticArmorItem> PNEUMATIC_LEGGINGS = registerPneumaticArmor("pneumatic_leggings",
            ArmorType.LEGGINGS);
    public static final DeferredItem<PneumaticArmorItem> PNEUMATIC_BOOTS = registerPneumaticArmor("pneumatic_boots",
            ArmorType.BOOTS);

    public static final DeferredItem<Item> COMPRESSED_IRON_SWORD = ITEMS.registerItem("compressed_iron_sword",
            props -> new Item(props.sword(ModToolMaterials.COMPRESSED_IRON, 3, -2.4f)));
    public static final DeferredItem<Item> COMPRESSED_IRON_AXE = ITEMS.registerItem("compressed_iron_axe",
            props -> new Item(props.axe(ModToolMaterials.COMPRESSED_IRON, 7.0F, -3.2F)));
    public static final DeferredItem<Item> COMPRESSED_IRON_PICKAXE = ITEMS.registerItem("compressed_iron_pickaxe",
            props -> new Item(props.pickaxe(ModToolMaterials.COMPRESSED_IRON, 1F, -2.8F)));
    public static final DeferredItem<Item> COMPRESSED_IRON_SHOVEL = ITEMS.registerItem("compressed_iron_shovel",
            props -> new Item(props.shovel(ModToolMaterials.COMPRESSED_IRON, 1.5F, -3F)));
    public static final DeferredItem<Item> COMPRESSED_IRON_HOE = ITEMS.registerItem("compressed_iron_hoe",
            props -> new Item(props.hoe(ModToolMaterials.COMPRESSED_IRON, -1F, -2F)));

    public static final DeferredItem<AssemblyProgramItem> ASSEMBLY_PROGRAM_LASER = register(AssemblyRecipe.AssemblyProgramType.LASER);
    public static final DeferredItem<AssemblyProgramItem> ASSEMBLY_PROGRAM_DRILL = register(AssemblyRecipe.AssemblyProgramType.DRILL);
    public static final DeferredItem<AssemblyProgramItem> ASSEMBLY_PROGRAM_DRILL_LASER = register(AssemblyRecipe.AssemblyProgramType.DRILL_LASER);

    public static final DeferredItem<EmptyPCBItem> EMPTY_PCB = ITEMS.registerItem("empty_pcb",
            EmptyPCBItem::new, props -> props
                    .component(ModDataComponents.ETCH_PROGRESS, 0)
                    .component(ModDataComponents.UV_EXPOSURE, 0));
    public static final DeferredItem<NonDespawningItem> UNASSEMBLED_PCB = ITEMS.registerItem("unassembled_pcb",
            NonDespawningItem::new);
    public static final DeferredItem<NonDespawningItem> FAILED_PCB = ITEMS.registerItem("failed_pcb",
            NonDespawningItem::new);

    public static final DeferredItem<NetworkComponentItem> DIAGNOSTIC_SUBROUTINE = register(NetworkComponentType.DIAGNOSTIC_SUBROUTINE);
    public static final DeferredItem<NetworkComponentItem> NETWORK_API = register(NetworkComponentType.NETWORK_API);
    public static final DeferredItem<NetworkComponentItem> NETWORK_DATA_STORAGE = register(NetworkComponentType.NETWORK_DATA_STORAGE);
    public static final DeferredItem<NetworkComponentItem> NETWORK_IO_PORT = register(NetworkComponentType.NETWORK_IO_PORT);
    public static final DeferredItem<NetworkComponentItem> NETWORK_REGISTRY = register(NetworkComponentType.NETWORK_REGISTRY);
    public static final DeferredItem<NetworkComponentItem> NETWORK_NODE = register(NetworkComponentType.NETWORK_NODE);

    public static final DeferredItem<DrillBitItem> IRON_DRILL_BIT = register(DrillBitType.IRON);
    public static final DeferredItem<DrillBitItem> COMPRESSED_IRON_DRILL_BIT = register(DrillBitType.COMPRESSED_IRON);
    public static final DeferredItem<DrillBitItem> DIAMOND_DRILL_BIT = register(DrillBitType.DIAMOND);
    public static final DeferredItem<DrillBitItem> NETHERITE_DRILL_BIT = register(DrillBitType.NETHERITE);

    public static final DeferredItem<DroneItem> DRONE = registerDrone("drone",
            DroneEntity::new, true, DyeColor.WHITE);
    public static final DeferredItem<DroneItem> LOGISTICS_DRONE = registerDrone("logistics_drone",
            LogisticsDroneEntity::new, false, DyeColor.RED);
    public static final DeferredItem<DroneItem> HARVESTING_DRONE = registerDrone("harvesting_drone",
            HarvestingDroneEntity::new, false, DyeColor.GREEN);
    public static final DeferredItem<DroneItem> GUARD_DRONE = registerDrone("guard_drone",
            GuardDroneEntity::new, false, DyeColor.BLUE);
    public static final DeferredItem<DroneItem> COLLECTOR_DRONE = registerDrone("collector_drone",
            CollectorDroneEntity::new, false, DyeColor.YELLOW);

    public static final DeferredItem<LogisticsFrameRequesterItem> LOGISTICS_FRAME_REQUESTER = ITEMS.registerItem("logistics_frame_requester",
            LogisticsFrameRequesterItem::new);
    public static final DeferredItem<LogisticsFrameStorageItem> LOGISTICS_FRAME_STORAGE = ITEMS.registerItem("logistics_frame_storage",
            LogisticsFrameStorageItem::new);
    public static final DeferredItem<LogisticsFrameDefaultStorageItem> LOGISTICS_FRAME_DEFAULT_STORAGE = ITEMS.registerItem("logistics_frame_default_storage",
            LogisticsFrameDefaultStorageItem::new);
    public static final DeferredItem<LogisticsFramePassiveProviderItem> LOGISTICS_FRAME_PASSIVE_PROVIDER = ITEMS.registerItem("logistics_frame_passive_provider",
            LogisticsFramePassiveProviderItem::new);
    public static final DeferredItem<LogisticsFrameActiveProviderItem> LOGISTICS_FRAME_ACTIVE_PROVIDER = ITEMS.registerItem("logistics_frame_active_provider",
            LogisticsFrameActiveProviderItem::new);

    public static final DeferredItem<SemiblockItem> HEAT_FRAME = ITEMS.registerItem("heat_frame",
            SemiblockItem::new);
    public static final DeferredItem<SemiblockItem> SPAWNER_AGITATOR = ITEMS.registerItem("spawner_agitator",
            SpawnerAgitatorItem::new);
    public static final DeferredItem<SemiblockItem> CROP_SUPPORT = ITEMS.registerItem("crop_support",
            SemiblockItem::new);
    public static final DeferredItem<SemiblockItem> TRANSFER_GADGET = ITEMS.registerItem("transfer_gadget",
            SemiblockItem::new);

    public static final DeferredItem<StandardGunAmmoItem> GUN_AMMO = ITEMS.registerItem("gun_ammo",
            StandardGunAmmoItem::new, ModItems::gunAmmoProps);
    public static final DeferredItem<IncendiaryGunAmmoItem> GUN_AMMO_INCENDIARY = ITEMS.registerItem("gun_ammo_incendiary",
            IncendiaryGunAmmoItem::new, ModItems::gunAmmoProps);
    public static final DeferredItem<WeightedGunAmmoItem> GUN_AMMO_WEIGHTED = ITEMS.registerItem("gun_ammo_weighted",
            WeightedGunAmmoItem::new, ModItems::gunAmmoProps);
    public static final DeferredItem<ArmorPiercingGunAmmoItem> GUN_AMMO_AP = ITEMS.registerItem("gun_ammo_ap",
            ArmorPiercingGunAmmoItem::new, ModItems::gunAmmoProps);
    public static final DeferredItem<ExplosiveGunAmmoItem> GUN_AMMO_EXPLOSIVE = ITEMS.registerItem("gun_ammo_explosive",
            ExplosiveGunAmmoItem::new, ModItems::gunAmmoProps);
    public static final DeferredItem<FreezingGunAmmoItem> GUN_AMMO_FREEZING = ITEMS.registerItem("gun_ammo_freezing",
            FreezingGunAmmoItem::new, ModItems::gunAmmoProps);

    public static final DeferredItem<TubeModuleItem> SAFETY_TUBE_MODULE = registerTubeModule("safety_tube_module",
            SafetyValveModule::new);
    public static final DeferredItem<TubeModuleItem> PRESSURE_GAUGE_MODULE = registerTubeModule("pressure_gauge_module",
            PressureGaugeModule::new);
    public static final DeferredItem<TubeModuleItem> FLOW_DETECTOR_MODULE = registerTubeModule("flow_detector_module",
            FlowDetectorModule::new);
    public static final DeferredItem<TubeModuleItem> AIR_GRATE_MODULE = registerTubeModule("air_grate_module",
            AirGrateModule::new);
    public static final DeferredItem<TubeModuleItem> REGULATOR_TUBE_MODULE = registerTubeModule("regulator_tube_module",
            RegulatorModule::new);
    public static final DeferredItem<TubeModuleItem> CHARGING_MODULE = registerTubeModule("charging_module",
            ChargingModule::new);
    public static final DeferredItem<TubeModuleItem> LOGISTICS_MODULE = registerTubeModule("logistics_module",
            LogisticsModule::new);
    public static final DeferredItem<TubeModuleItem> REDSTONE_MODULE = registerTubeModule("redstone_module",
            RedstoneModule::new);
    public static final DeferredItem<TubeModuleItem> VACUUM_MODULE = registerTubeModule("vacuum_module",
            VacuumModule::new);
    public static final DeferredItem<TubeModuleItem> THERMOSTAT_MODULE = registerTubeModule("thermostat_module",
            ThermostatModule::new);

    public static final DeferredItem<BucketItem> OIL_BUCKET = registerBucket("oil_bucket",
            ModFluids.OIL);
    public static final DeferredItem<BucketItem> ETCHING_ACID_BUCKET = registerBucket("etching_acid_bucket",
            ModFluids.ETCHING_ACID);
    public static final DeferredItem<BucketItem> PLASTIC_BUCKET = ITEMS.registerItem("plastic_bucket",
            FluidPlastic.Bucket::new, ModItems::filledBucketProps);
    public static final DeferredItem<BucketItem> DIESEL_BUCKET = registerBucket("diesel_bucket",
            ModFluids.DIESEL);
    public static final DeferredItem<BucketItem> KEROSENE_BUCKET = registerBucket("kerosene_bucket",
            ModFluids.KEROSENE);
    public static final DeferredItem<BucketItem> GASOLINE_BUCKET = registerBucket("gasoline_bucket",
            ModFluids.GASOLINE);
    public static final DeferredItem<BucketItem> LPG_BUCKET = registerBucket("lpg_bucket",
            ModFluids.LPG);
    public static final DeferredItem<BucketItem> LUBRICANT_BUCKET = registerBucket("lubricant_bucket",
            ModFluids.LUBRICANT);
    public static final DeferredItem<BucketItem> MEMORY_ESSENCE_BUCKET = registerBucket("memory_essence_bucket",
            ModFluids.MEMORY_ESSENCE);
    public static final DeferredItem<BucketItem> YEAST_CULTURE_BUCKET = registerBucket("yeast_culture_bucket",
            ModFluids.YEAST_CULTURE);
    public static final DeferredItem<BucketItem> ETHANOL_BUCKET = registerBucket("ethanol_bucket",
            ModFluids.ETHANOL);
    public static final DeferredItem<BucketItem> VEGETABLE_OIL_BUCKET = registerBucket("vegetable_oil_bucket",
            ModFluids.VEGETABLE_OIL);
    public static final DeferredItem<BucketItem> BIODIESEL_BUCKET = registerBucket("biodiesel_bucket",
            ModFluids.BIODIESEL);

    static {
        for (BuiltinUpgrade bu : BuiltinUpgrade.values()) {
            registerUpgrade(bu);
        }
    }

    /* -----------------------*/

    private static Item.Properties pressurizableProps(Item.Properties props) {
        return props.component(ModDataComponents.AIR, 0).enchantable(9);  // same enchantability as iron or compressed iron
    }

    private static Item.Properties pressurizableToolProps(Item.Properties props) {
        return pressurizableProps(props).stacksTo(1);
    }

    private static Item.Properties filledBucketProps(Item.Properties props) {
        return props.stacksTo(1).craftRemainder(Items.BUCKET);
    }

    private static Item.Properties gunAmmoProps(Item.Properties props) {
        // note: max uses (MAX_DAMAGE component) for each ammo type is set in config, which isn't available at this point
        //       hence the arbitrary durability value, which is overridden by getMaxDamage() for each ammo type
        return props.setNoCombineRepair().durability(2000).enchantable(9);
    }

    private static DeferredItem<NetworkComponentItem> register(NetworkComponentType type) {
        return ITEMS.registerItem(type.getRegistryName(), props -> new NetworkComponentItem(props, type));
    }

    private static DeferredItem<AssemblyProgramItem> register(AssemblyProgramType type) {
        return ITEMS.registerItem(type.getRegistryName(), props -> new AssemblyProgramItem(props, type));
    }

    private static DeferredItem<DrillBitItem> register(DrillBitType type) {
        return ITEMS.registerItem(type.getRegistryName(), props -> new DrillBitItem(props, type), props -> props.stacksTo(1));
    }

    private static DeferredItem<AirCanisterItem> registerCanister(String name, AirCanisterItem.CanisterType type) {
        return ITEMS.registerItem(name, props -> new AirCanisterItem(props, type),
                props -> pressurizableProps(props).component(ModDataComponents.CHARGING_MODE, ChargeMode.NONE));
    }

    private static DeferredItem<PneumaticArmorItem> registerPneumaticArmor(String name, ArmorType type) {
        return ITEMS.registerItem(name, props -> new PneumaticArmorItem(props, type),
                props -> props.component(ModDataComponents.AIR, 0).humanoidArmor(ModArmorMaterials.PNEUMATIC, type));
    }

    private static DeferredItem<DroneItem> registerDrone(String name, BiFunction<Level, Player, DroneEntity> droneCreator, boolean programmable, DyeColor defaultColor) {
        return ITEMS.registerItem(name, props -> new DroneItem(props, droneCreator, programmable, defaultColor),
                props -> pressurizableProps(props)
                        .component(ModDataComponents.DRONE_COLOR, defaultColor.getId())
                        .component(ModDataComponents.STORED_FLUID, SimpleFluidContent.EMPTY));
    }

    private static DeferredItem<TubeModuleItem> registerTubeModule(String name, BiFunction<Direction, PressureTubeBlockEntity, AbstractTubeModule> moduleFactory) {
        return ITEMS.registerItem(name, props -> new TubeModuleItem(props, moduleFactory));
    }

    private static DeferredItem<BucketItem> registerBucket(String name, Supplier<? extends Fluid> sup) {
        return ITEMS.registerItem(name, props -> new PneumaticCraftBucketItem(sup.get(), props), ModItems::filledBucketProps);
    }

    private static DeferredItem<Item> registerFood(String name, FoodProperties food) {
        return ITEMS.registerSimpleItem(name, props -> props.food(food));
    }

    private static void registerUpgrade(BuiltinUpgrade builtin) {
        PNCUpgrade pncUpgrade = builtin.registerUpgrade();
        IntStream.rangeClosed(1, builtin.getMaxTier()).forEach(tier ->
                ITEMS.registerItem(pncUpgrade.getItemRegistryName(tier).getPath(),
                        props -> new UpgradeItem(pncUpgrade, tier, props), props -> props.rarity(builtin.getRarity()))
        );
    }
}
