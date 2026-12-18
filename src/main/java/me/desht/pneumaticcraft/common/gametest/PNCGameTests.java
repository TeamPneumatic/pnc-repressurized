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

package me.desht.pneumaticcraft.common.gametest;

import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.common.block.OmnidirectionalHopperBlock;
import me.desht.pneumaticcraft.common.block.entity.SmartSyncTank;
import me.desht.pneumaticcraft.common.block.entity.heat.CreativeCompressedIronBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.hopper.OmnidirectionalHopperBlockEntity;
import me.desht.pneumaticcraft.common.block.entity.processing.RefineryControllerBlockEntity;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import me.desht.pneumaticcraft.common.registry.ModEntityTypes;
import me.desht.pneumaticcraft.common.registry.ModFluids;
import me.desht.pneumaticcraft.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

/**
 * In-world tests for the item, fluid and energy capabilities of PneumaticCraft blocks, items and entities. They only
 * get registered when game tests are enabled (the {@code gameTestServer} run, or in a dev environment), and are run
 * with {@code ./gradlew runGameTestServer} (or with the {@code /test} command in a dev client).
 */
public class PNCGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, Names.MOD_ID);
    private static final Identifier STRUCTURE = RL("gametest/empty_5x5x5");
    private static final List<Test> TESTS = new ArrayList<>();

    private record Test(String name, int maxTicks, boolean required) {
    }

    public static void register(IEventBus modBus) {
        if (!GameTestHooks.isGametestEnabled()) return;

        test("omni_hopper_moves_items_between_chests", 200, true, PNCGameTests::omniHopperChestToChest);
        test("vanilla_hopper_fills_omni_hopper", 200, true, PNCGameTests::vanillaHopperIntoOmniHopper);
        test("vanilla_hopper_empties_omni_hopper", 200, true, PNCGameTests::vanillaHopperFromOmniHopper);
        test("omni_hopper_capability_transactions", 20, true, PNCGameTests::omniHopperTransactions);
        test("uv_light_box_accepts_only_empty_pcb", 20, true, PNCGameTests::uvLightBoxValidity);
        test("tank_capability_transactions", 20, true, PNCGameTests::tankTransactions);
        test("liquid_hopper_fills_tank", 200, true, PNCGameTests::liquidHopperIntoTank);
        test("refinery_fills_output_tanks", 1200, true, PNCGameTests::refineryOutputs);
        test("flux_compressor_energy_capability", 20, true, PNCGameTests::fluxCompressorEnergy);
        test("omni_hopper_save_load", 20, true, PNCGameTests::omniHopperSaveLoad);
        test("omni_hopper_loads_old_format", 20, true, PNCGameTests::omniHopperLegacyLoad);
        test("tank_save_load", 20, true, PNCGameTests::tankSaveLoad);
        test("tank_item_fluid_capability", 20, true, PNCGameTests::tankItemFluid);
        test("oil_bucket_fluid_capability", 20, true, PNCGameTests::oilBucketFluid);
        test("drone_item_capability", 20, false, PNCGameTests::droneItems);

        TEST_FUNCTIONS.register(modBus);
        modBus.addListener(PNCGameTests::registerTests);
    }

    private static void test(String name, int maxTicks, boolean required, Consumer<GameTestHelper> function) {
        TEST_FUNCTIONS.register(name, () -> function);
        TESTS.add(new Test(name, maxTicks, required));
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(RL("default"));
        for (Test test : TESTS) {
            event.registerTest(RL(test.name()), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, RL(test.name())),
                    new TestData<>(env, STRUCTURE, test.maxTicks(), 1, test.required())
            ));
        }
    }

    // ---------------------------------------------------------------- items

    private static void omniHopperChestToChest(GameTestHelper helper) {
        BlockPos top = new BlockPos(2, 3, 2), hopper = new BlockPos(2, 2, 2), bottom = new BlockPos(2, 1, 2);
        helper.setBlock(top, Blocks.CHEST);
        helper.setBlock(hopper, omniHopper(Direction.UP, Direction.DOWN));
        helper.setBlock(bottom, Blocks.CHEST);
        helper.getBlockEntity(top, ChestBlockEntity.class).setItem(0, new ItemStack(Items.COBBLESTONE, 10));

        helper.succeedWhen(() -> {
            assertCount(helper, itemHandler(helper, bottom, Direction.UP), cobblestone(), 10, "lower chest");
            assertCount(helper, itemHandler(helper, top, Direction.DOWN), cobblestone(), 0, "upper chest");
        });
    }

    private static void vanillaHopperIntoOmniHopper(GameTestHelper helper) {
        BlockPos hopper = new BlockPos(2, 2, 2), omni = new BlockPos(2, 1, 2);
        helper.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        // output into a solid block, so the items stay in the omni hopper
        helper.setBlock(omni, omniHopper(Direction.UP, Direction.EAST));
        helper.setBlock(omni.east(), Blocks.STONE);
        insertItems(helper, itemHandler(helper, hopper, Direction.UP), cobblestone(), 3);

        helper.succeedWhen(() -> assertCount(helper, itemHandler(helper, omni, null), cobblestone(), 3, "omni hopper"));
    }

    private static void vanillaHopperFromOmniHopper(GameTestHelper helper) {
        BlockPos omni = new BlockPos(2, 3, 2), hopper = new BlockPos(2, 2, 2), chest = new BlockPos(2, 1, 2);
        // the omni hopper points into stone, so only the vanilla hopper below can take items out of it
        helper.setBlock(omni, omniHopper(Direction.NORTH, Direction.EAST));
        helper.setBlock(omni.east(), Blocks.STONE);
        helper.setBlock(omni.north(), Blocks.STONE);
        helper.setBlock(hopper, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        helper.setBlock(chest, Blocks.CHEST);
        insertItems(helper, itemHandler(helper, omni, null), cobblestone(), 4);

        helper.succeedWhen(() -> assertCount(helper, itemHandler(helper, chest, Direction.UP), cobblestone(), 4, "chest"));
    }

    private static void omniHopperTransactions(GameTestHelper helper) {
        BlockPos omni = new BlockPos(2, 2, 2);
        helper.setBlock(omni, omniHopper(Direction.NORTH, Direction.EAST));
        helper.setBlock(omni.east(), Blocks.STONE);
        helper.setBlock(omni.north(), Blocks.STONE);
        ResourceHandler<ItemResource> handler = itemHandler(helper, omni, null);
        int capacity = OmnidirectionalHopperBlockEntity.INVENTORY_SIZE * 64;

        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(cobblestone(), 1000, tx);
            check(helper, inserted == capacity, "insert should be limited to " + capacity + ", was " + inserted);
            // not committed
        }
        assertCount(helper, handler, cobblestone(), 0, "omni hopper after an aborted insert");

        insertItems(helper, handler, cobblestone(), 100);
        assertCount(helper, handler, cobblestone(), 100, "omni hopper after insert");
        check(helper, helper.getBlockEntity(omni, OmnidirectionalHopperBlockEntity.class)
                .getItemHandler(null).getAmountAsInt(0) == 64, "first slot should hold 64 items");

        try (Transaction tx = Transaction.openRoot()) {
            int extracted = handler.extract(cobblestone(), 30, tx);
            check(helper, extracted == 30, "extracted " + extracted + " instead of 30");
            tx.commit();
        }
        assertCount(helper, handler, cobblestone(), 70, "omni hopper after extract");
        helper.succeed();
    }

    private static void uvLightBoxValidity(GameTestHelper helper) {
        BlockPos box = new BlockPos(2, 1, 2);
        helper.setBlock(box, ModBlocks.UV_LIGHT_BOX.get());
        ResourceHandler<ItemResource> handler = itemHandler(helper, box, Direction.UP);

        try (Transaction tx = Transaction.openRoot()) {
            check(helper, handler.insert(ItemResource.of(Items.DIRT), 1, tx) == 0, "UV light box accepted dirt");
            int pcbs = handler.insert(ItemResource.of(ModItems.EMPTY_PCB.get()), 5, tx);
            check(helper, pcbs == 1, "UV light box should take one empty PCB at a time, took " + pcbs);
            tx.commit();
        }
        assertCount(helper, handler, ItemResource.of(ModItems.EMPTY_PCB.get()), 1, "UV light box");
        helper.succeed();
    }

    // ---------------------------------------------------------------- fluids

    private static void tankTransactions(GameTestHelper helper) {
        BlockPos tank = new BlockPos(2, 1, 2);
        helper.setBlock(tank, ModBlocks.TANK_SMALL.get());
        ResourceHandler<FluidResource> handler = fluidHandler(helper, tank, Direction.UP);

        try (Transaction tx = Transaction.openRoot()) {
            check(helper, handler.insert(water(), 1000, tx) == 1000, "tank refused 1000 mB of water");
        }
        assertCount(helper, handler, water(), 0, "tank after an aborted insert");

        try (Transaction tx = Transaction.openRoot()) {
            handler.insert(water(), 3000, tx);
            tx.commit();
        }
        assertCount(helper, handler, water(), 3000, "tank after insert");

        try (Transaction tx = Transaction.openRoot()) {
            int lava = handler.insert(FluidResource.of(Fluids.LAVA), 1000, tx);
            check(helper, lava == 0, "tank holding water accepted " + lava + " mB of lava");
            check(helper, handler.extract(water(), 1200, tx) == 1200, "could not extract 1200 mB of water");
            tx.commit();
        }
        assertCount(helper, handler, water(), 1800, "tank after extract");
        helper.succeed();
    }

    private static void liquidHopperIntoTank(GameTestHelper helper) {
        BlockPos hopper = new BlockPos(2, 2, 2), tank = new BlockPos(2, 1, 2);
        helper.setBlock(hopper, ModBlocks.LIQUID_HOPPER.get().defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN)
                .setValue(OmnidirectionalHopperBlock.INPUT_FACING, Direction.UP));
        helper.setBlock(tank, ModBlocks.TANK_SMALL.get());
        try (Transaction tx = Transaction.openRoot()) {
            check(helper, fluidHandler(helper, hopper, Direction.UP).insert(water(), 2000, tx) == 2000, "liquid hopper refused 2000 mB of water");
            tx.commit();
        }

        helper.succeedWhen(() -> assertCount(helper, fluidHandler(helper, tank, Direction.UP), water(), 2000, "tank"));
    }

    private static void refineryOutputs(GameTestHelper helper) {
        BlockPos controller = new BlockPos(2, 1, 2), heater = new BlockPos(1, 1, 2);
        helper.setBlock(controller, ModBlocks.REFINERY.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(controller.above(), ModBlocks.REFINERY_OUTPUT.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(controller.above(2), ModBlocks.REFINERY_OUTPUT.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        helper.setBlock(heater, ModBlocks.CREATIVE_COMPRESSED_IRON_BLOCK.get());
        helper.getBlockEntity(heater, CreativeCompressedIronBlockEntity.class).targetTemperature = 573;
        // the GUI copies of the output tanks are only updated while someone has the GUI open
        helper.getBlockEntity(controller, RefineryControllerBlockEntity.class).incPlayersUsing();
        try (Transaction tx = Transaction.openRoot()) {
            FluidResource oil = FluidResource.of(ModFluids.OIL.get());
            check(helper, fluidHandler(helper, controller, Direction.NORTH).insert(oil, 2000, tx) == 2000, "refinery refused 2000 mB of oil");
            tx.commit();
        }

        // 2 outputs: 10 mB oil -> 4 mB diesel + 2 mB LPG
        helper.succeedWhen(() -> {
            RefineryControllerBlockEntity be = helper.getBlockEntity(controller, RefineryControllerBlockEntity.class);
            check(helper, be.getInputTank().getFluidAmount() < 2000, "no oil was refined; temperature " + be.getHeatExchanger(null).getTemperature());
            ResourceHandler<FluidResource> out1 = fluidHandler(helper, controller.above(), Direction.DOWN);
            ResourceHandler<FluidResource> out2 = fluidHandler(helper, controller.above(2), Direction.DOWN);
            check(helper, out1.getResource(0).equals(FluidResource.of(ModFluids.DIESEL.get())) && out1.getAmountAsInt(0) >= 40,
                    "first output holds " + out1.getAmountAsInt(0) + " " + out1.getResource(0) + ", expected at least 40 mB diesel");
            check(helper, out2.getResource(0).equals(FluidResource.of(ModFluids.LPG.get())) && out2.getAmountAsInt(0) >= 20,
                    "second output holds " + out2.getAmountAsInt(0) + " " + out2.getResource(0) + ", expected at least 20 mB LPG");
            check(helper, guiSyncedFluid(be.outputsSynced[0]).getAmount() > 0, "GUI copy of the first output tank isn't synced");
        });
    }

    // ---------------------------------------------------------------- energy

    private static void fluxCompressorEnergy(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.FLUX_COMPRESSOR.get());
        EnergyHandler energy = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(pos), Direction.UP);
        check(helper, energy != null, "flux compressor has no energy capability on its top face");

        try (Transaction tx = Transaction.openRoot()) {
            check(helper, energy.insert(5000, tx) == 5000, "flux compressor refused 5000 FE");
        }
        check(helper, energy.getAmountAsInt() == 0, "energy stored after an aborted insert: " + energy.getAmountAsInt());

        try (Transaction tx = Transaction.openRoot()) {
            energy.insert(5000, tx);
            tx.commit();
        }
        // the compressor may already have used some of it, but not much in the same tick
        check(helper, energy.getAmountAsInt() == 5000, "energy stored after insert: " + energy.getAmountAsInt());
        helper.succeed();
    }

    // ---------------------------------------------------------------- saving and loading

    private static void omniHopperSaveLoad(GameTestHelper helper) {
        BlockPos omni = new BlockPos(2, 2, 2);
        BlockState state = omniHopper(Direction.NORTH, Direction.EAST);
        helper.setBlock(omni, state);
        insertItems(helper, itemHandler(helper, omni, null), cobblestone(), 70);
        insertItems(helper, itemHandler(helper, omni, null), ItemResource.of(Items.DIAMOND), 5);

        CompoundTag tag = helper.getBlockEntity(omni, OmnidirectionalHopperBlockEntity.class)
                .saveWithFullMetadata(helper.getLevel().registryAccess());
        CompoundTag items = tag.getCompoundOrEmpty("Items");
        check(helper, items.getIntOr("Size", -1) == OmnidirectionalHopperBlockEntity.INVENTORY_SIZE,
                "saved inventory has no Size " + OmnidirectionalHopperBlockEntity.INVENTORY_SIZE + ": " + items);
        check(helper, items.getListOrEmpty("Items").size() == 3, "expected 3 saved stacks: " + items);

        BlockEntity loaded = reload(helper, omni, state, tag);
        ResourceHandler<ItemResource> handler = ((OmnidirectionalHopperBlockEntity) loaded).getItemHandler(null);
        assertCount(helper, handler, cobblestone(), 70, "reloaded omni hopper");
        assertCount(helper, handler, ItemResource.of(Items.DIAMOND), 5, "reloaded omni hopper");
        helper.succeed();
    }

    private static void omniHopperLegacyLoad(GameTestHelper helper) {
        BlockPos omni = new BlockPos(2, 2, 2);
        BlockState state = omniHopper(Direction.NORTH, Direction.EAST);
        helper.setBlock(omni, state);

        // inventory as saved by PneumaticCraft 1.21.1 (NeoForge ItemStackHandler)
        CompoundTag stack = new CompoundTag();
        stack.putByte("Slot", (byte) 2);
        stack.putString("id", "minecraft:cobblestone");
        stack.putInt("count", 12);
        ListTag list = new ListTag();
        list.add(stack);
        CompoundTag items = new CompoundTag();
        items.put("Items", list);
        items.putInt("Size", OmnidirectionalHopperBlockEntity.INVENTORY_SIZE);
        CompoundTag tag = helper.getBlockEntity(omni, OmnidirectionalHopperBlockEntity.class)
                .saveWithFullMetadata(helper.getLevel().registryAccess());
        tag.put("Items", items);

        OmnidirectionalHopperBlockEntity loaded = (OmnidirectionalHopperBlockEntity) reload(helper, omni, state, tag);
        ResourceHandler<ItemResource> handler = loaded.getItemHandler(null);
        check(helper, handler.getAmountAsInt(2) == 12 && handler.getResource(2).equals(cobblestone()),
                "slot 2 should hold 12 cobblestone, holds " + handler.getAmountAsInt(2) + " " + handler.getResource(2));
        helper.succeed();
    }

    private static void tankSaveLoad(GameTestHelper helper) {
        BlockPos tank = new BlockPos(2, 1, 2);
        BlockState state = ModBlocks.TANK_SMALL.get().defaultBlockState();
        helper.setBlock(tank, state);
        FluidResource oil = FluidResource.of(ModFluids.OIL.get());
        try (Transaction tx = Transaction.openRoot()) {
            fluidHandler(helper, tank, Direction.UP).insert(oil, 2500, tx);
            tx.commit();
        }
        CompoundTag tag = helper.getLevel().getBlockEntity(helper.absolutePos(tank))
                .saveWithFullMetadata(helper.getLevel().registryAccess());

        reload(helper, tank, state, tag);
        assertCount(helper, fluidHandler(helper, tank, Direction.UP), oil, 2500, "reloaded tank");
        helper.succeed();
    }

    // ---------------------------------------------------------------- item and entity capabilities

    private static void tankItemFluid(GameTestHelper helper) {
        ItemStacksResourceHandler inv = new ItemStacksResourceHandler(1);
        try (Transaction tx = Transaction.openRoot()) {
            inv.insert(ItemResource.of(ModBlocks.TANK_SMALL.get()), 1, tx);
            tx.commit();
        }
        ResourceHandler<FluidResource> fluid = ItemAccess.forHandlerIndex(inv, 0).getCapability(Capabilities.Fluid.ITEM);
        check(helper, fluid != null, "small tank item has no fluid capability");
        try (Transaction tx = Transaction.openRoot()) {
            check(helper, fluid.insert(water(), 1000, tx) == 1000, "small tank item refused 1000 mB of water");
            tx.commit();
        }

        // the fluid must be stored on the item itself
        ResourceHandler<FluidResource> again = ItemAccess.forHandlerIndex(inv, 0).getCapability(Capabilities.Fluid.ITEM);
        assertCount(helper, again, water(), 1000, "small tank item");
        check(helper, inv.getResource(0).is(ModBlocks.TANK_SMALL.get().asItem()), "tank item turned into " + inv.getResource(0));
        helper.succeed();
    }

    private static void oilBucketFluid(GameTestHelper helper) {
        ResourceHandler<FluidResource> fluid = ItemAccess.forStack(new ItemStack(ModItems.OIL_BUCKET.get()))
                .getCapability(Capabilities.Fluid.ITEM);
        check(helper, fluid != null, "oil bucket has no fluid capability");
        assertCount(helper, fluid, FluidResource.of(ModFluids.OIL.get()), 1000, "oil bucket");
        helper.succeed();
    }

    private static void droneItems(GameTestHelper helper) {
        Entity drone = helper.spawn(ModEntityTypes.DRONE.get(), new BlockPos(2, 2, 2));
        ResourceHandler<ItemResource> inv = drone.getCapability(Capabilities.Item.ENTITY, null);
        check(helper, inv != null, "drone has no item capability");
        insertItems(helper, inv, cobblestone(), 1);
        assertCount(helper, inv, cobblestone(), 1, "drone inventory");
        drone.discard();
        helper.succeed();
    }

    // ---------------------------------------------------------------- helpers

    // not constants: item components are bound after mod construction
    private static ItemResource cobblestone() {
        return ItemResource.of(Items.COBBLESTONE);
    }

    private static FluidResource water() {
        return FluidResource.of(Fluids.WATER);
    }

    private static BlockState omniHopper(Direction input, Direction output) {
        return ModBlocks.OMNIDIRECTIONAL_HOPPER.get().defaultBlockState()
                .setValue(OmnidirectionalHopperBlock.INPUT_FACING, input)
                .setValue(BlockStateProperties.FACING, output);
    }

    private static BlockEntity reload(GameTestHelper helper, BlockPos pos, BlockState state, CompoundTag tag) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, state);
        BlockEntity be = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        check(helper, be != null, "no block entity after placing " + state);
        be.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        return be;
    }

    private static ResourceHandler<ItemResource> itemHandler(GameTestHelper helper, BlockPos pos, Direction side) {
        ResourceHandler<ItemResource> handler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(pos), side);
        check(helper, handler != null, "no item capability at " + pos + " (" + side + ")");
        return handler;
    }

    private static ResourceHandler<FluidResource> fluidHandler(GameTestHelper helper, BlockPos pos, Direction side) {
        ResourceHandler<FluidResource> handler = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(pos), side);
        check(helper, handler != null, "no fluid capability at " + pos + " (" + side + ")");
        return handler;
    }

    private static void insertItems(GameTestHelper helper, ResourceHandler<ItemResource> handler, ItemResource resource, int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = handler.insert(resource, amount, tx);
            check(helper, inserted == amount, "inserted " + inserted + " of " + amount + " " + resource);
            tx.commit();
        }
    }

    private static <T extends Resource> void assertCount(GameTestHelper helper, ResourceHandler<T> handler, T resource, int expected, String what) {
        int count = 0;
        for (int i = 0; i < handler.size(); i++) {
            if (handler.getResource(i).equals(resource)) count += handler.getAmountAsInt(i);
        }
        check(helper, count == expected, what + " holds " + count + " " + resource + ", expected " + expected);
    }

    /**
     * {@return the fluid that a smart sync tank sends to clients with the GUI open}
     */
    private static FluidStack guiSyncedFluid(SmartSyncTank tank) {
        try {
            Field field = SmartSyncTank.class.getDeclaredField("syncedFluidStackGui");
            field.setAccessible(true);
            return (FluidStack) field.get(tank);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) throw helper.assertionException(Component.literal(message));
    }
}
