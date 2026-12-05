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

package me.desht.pneumaticcraft.common.block.entity.hopper;

import me.desht.pneumaticcraft.api.data.PneumaticCraftTags;
import me.desht.pneumaticcraft.common.block.OmnidirectionalHopperBlock;
import me.desht.pneumaticcraft.common.block.entity.RedstoneController;
import me.desht.pneumaticcraft.common.config.ConfigHelper;
import me.desht.pneumaticcraft.common.inventory.OmnidirectionalHopperMenu;
import me.desht.pneumaticcraft.common.inventory.handler.ComparatorItemStackHandler;
import me.desht.pneumaticcraft.common.network.GuiSynced;
import me.desht.pneumaticcraft.common.registry.ModBlockEntityTypes;
import me.desht.pneumaticcraft.common.upgrades.ModUpgrades;
import me.desht.pneumaticcraft.common.util.IOHelper;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

public class OmnidirectionalHopperBlockEntity extends AbstractHopperBlockEntity<OmnidirectionalHopperBlockEntity> {
    public static final int INVENTORY_SIZE = 5;

    private final ComparatorItemStackHandler itemHandler = new ComparatorItemStackHandler(this, getInvSize());
    @GuiSynced
    public boolean roundRobin;
    private int rrSlot;
    @GuiSynced
    private final RedstoneController<OmnidirectionalHopperBlockEntity> rsController = new RedstoneController<>(this);
    private final Lazy<BlockCapabilityCache<ResourceHandler<ItemResource>,Direction>> inputCache = Lazy.of(() -> createItemHandlerCache(inputDir));
    private final Lazy<BlockCapabilityCache<ResourceHandler<ItemResource>,Direction>> outputCache = Lazy.of(() -> createItemHandlerCache(getRotation()));

    public OmnidirectionalHopperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.OMNIDIRECTIONAL_HOPPER.get(), pos, state);
    }

    protected int getInvSize() {
        return INVENTORY_SIZE;
    }

    private BlockCapabilityCache<ResourceHandler<ItemResource>,Direction> getInputCache() {
        return inputCache.get();
    }

    private BlockCapabilityCache<ResourceHandler<ItemResource>,Direction> getOutputCache() {
        return outputCache.get();
    }

    protected int getComparatorValueInternal() {
        return itemHandler.getComparatorValue();
    }

    protected boolean doExport(final int maxItems) {
        Direction outputDir = getRotation();

        ResourceHandler<ItemResource> destInv = IOHelper.getCapability(getOutputCache());

        int notExported = maxItems;
        if (destInv != null) {
            notExported = exportToInventory(destInv, maxItems);
        } else if (getUpgrades(ModUpgrades.ENTITY_TRACKER.get()) > 0) {
            notExported = tryEntityExport(maxItems, outputDir.getOpposite());
        }
        if (notExported == maxItems && ConfigHelper.common().machines.omniHopperDispenser.get() && getUpgrades(ModUpgrades.DISPENSER.get()) > 0) {
            notExported = exportToInventory(new DropInWorldHandler(getLevel(), getBlockPos(), outputDir), maxItems);
        }
        return notExported < maxItems;
    }

    private int tryEntityExport(int maxItems, Direction dir) {
        for (Entity e : cachedOutputEntities) {
            if (!e.isAlive()) continue;
            int notExported = IOHelper.getSidedInventoryForEntity(e, dir).map(h -> exportToInventory(h, maxItems)).orElse(maxItems);
            if (notExported < maxItems) return notExported;
        }
        return maxItems;
    }

    private int exportToInventory(ResourceHandler<ItemResource> otherHandler, int maxItems) {
        int remaining = maxItems;
        for (int i = 0; i < itemHandler.size(); i++) {
            int slot = actualSlot(i);
            int amount = itemHandler.getStackInSlot(slot).getCount();
            ItemStack exportedStack = IOHelper.extract(itemHandler, slot, amount - leaveMaterialCount, true);  //getStackInSlot(actualSlot(i));
            if (exportedStack.getCount() > leaveMaterialCount) {
                exportedStack.setCount(Math.min(exportedStack.getCount(), remaining));
                int exportedCount;
                try (Transaction tx = Transaction.openRoot()) {
                    exportedCount = exportedStack.getCount() - IOHelper.insert(otherHandler, exportedStack, tx).getCount();
                    if (exportedCount > 0 && (isCreative || IOHelper.extract(itemHandler, slot, exportedCount, tx).getCount() == exportedCount)) {
                        tx.commit();
                    } else {
                        exportedCount = 0;
                    }
                }
                remaining -= exportedCount;
                if (remaining <= leaveMaterialCount) {
                    if (roundRobin) {
                        rrSlot = slot + 1;
                        if (rrSlot >= itemHandler.size()) rrSlot = 0;
                    }
                    break;
                }
            }
        }
        return remaining;
    }

    private int actualSlot(int i) {
        if (roundRobin) {
            int slot = rrSlot + i;
            if (slot >= itemHandler.size()) slot -= itemHandler.size();
            return slot;
        } else {
            return i;
        }
    }

    protected boolean doImport(final int maxItems) {
        boolean success = false;

        if (isInventoryFull()) {
            return false;
        }

        ResourceHandler<ItemResource> srcInv = IOHelper.getCapability(getInputCache());

        // Suck from input inventory
        if (srcInv != null) {
            int imported = importFromInventory(srcInv, maxItems, false);
            return imported > 0;
        } else if (getUpgrades(ModUpgrades.ENTITY_TRACKER.get()) > 0 && tryEntityImport(maxItems) > 0) {
            return true;
        }

        // Suck in item entities in front of the input
        if (!isInputBlocked()) {
            for (Entity e : cachedInputEntities) {
                if (e.isAlive() && e instanceof ItemEntity entity) {
                    ItemStack remainder = IOHelper.insert(itemHandler, entity.getItem(), false);
                    if (remainder.isEmpty()) {
                        entity.discard();
                        success = true;
                    } else if (remainder.getCount() < entity.getItem().getCount()) {
                        // some but not all were inserted
                        entity.setItem(remainder);
                        success = true;
                    }
                }
            }
        }

        return success;
    }

    private int tryEntityImport(int maxItems) {
        Direction dir = inputDir.getOpposite();
        int remaining = maxItems;
        for (Entity e : cachedInputEntities) {
            if (e.isAlive() && !e.is(PneumaticCraftTags.EntityTypes.OMNIHOPPER_BLACKLISTED)) {
                final int r = remaining;
                boolean playerArmor = e instanceof Player && dir.getAxis().isHorizontal();
                int imported = IOHelper.getSidedInventoryForEntity(e, dir)
                        .map(h -> importFromInventory(h, r, playerArmor))
                        .orElse(0);
                remaining -= imported;
                if (remaining <= 0) return maxItems - remaining;
            }
        }
        return 0;
    }

    private int importFromInventory(ResourceHandler<ItemResource> inv, int maxItems, boolean playerArmor) {
        int remaining = maxItems;
        for (int i = 0; i < inv.size(); i++) {
            if (IOHelper.getStack(inv, i).isEmpty()) continue;
            ItemStack toExtract = IOHelper.extract(inv, i, remaining, true);
            if (playerArmor && EnchantmentHelper.has(toExtract, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                continue;
            }
            int transferred;
            try (Transaction tx = Transaction.openRoot()) {
                transferred = toExtract.getCount() - IOHelper.insertStacked(itemHandler, toExtract, tx).getCount();
                if (transferred > 0 && IOHelper.extract(inv, i, transferred, tx).getCount() == transferred) {
                    tx.commit();
                } else {
                    transferred = 0;
                }
            }
            if (transferred > 0) {
                remaining -= transferred;
                if (remaining <= 0) {
                    return maxItems;
                }
            }
        }
        return maxItems - remaining;
    }

    private boolean isInventoryFull() {
        for (int i = 0; i < itemHandler.size(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void setupInputOutputRegions() {
        // Ensure the input region also contains the hollow part of the hopper itself
        AABB bowl = OmnidirectionalHopperBlock.INPUT_SHAPES.get(inputDir).bounds().move(worldPosition);
        inputAABB = bowl.minmax(new AABB(worldPosition.relative(inputDir)));
        // output zone is a bit simpler
        outputAABB = new AABB(getBlockPos().relative(getRotation()));

        inputCache.invalidate();
        outputCache.invalidate();

        cachedInputEntities.clear();
        cachedOutputEntities.clear();
    }

    @Override
    boolean shouldScanForEntities(Direction dir) {
        if (isInputBlocked() || dir == getRotation() && getUpgrades(ModUpgrades.ENTITY_TRACKER.get()) == 0) {
            return false;
        }
        BlockEntity te = getCachedNeighbor(dir);
        return te == null || IOHelper.getInventoryForBlock(te, dir.getOpposite()).isEmpty();
    }

    @Override
    public int getItemTransferInterval() {
        return 8 / (1 << getUpgrades(ModUpgrades.SPEED.get()));
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.put("Items", itemHandler.serializeNBT(provider));
        tag.putBoolean("RoundRobin", roundRobin);
        if (roundRobin) tag.putInt("RRSlot", rrSlot);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);

        itemHandler.deserializeNBT(provider, tag.getCompoundOrEmpty("Items"));
        roundRobin = tag.getBooleanOr("RoundRobin", false);
        rrSlot = tag.getIntOr("RRSlot", 0);
    }

    @Override
    public ResourceHandler<ItemResource> getItemHandler(@org.jetbrains.annotations.Nullable Direction dir) {
        return itemHandler;
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory playerInventory, Player playerEntity) {
        return new OmnidirectionalHopperMenu(i, playerInventory, getBlockPos());
    }

    @Override
    public void handleGUIButtonPress(String tag, boolean shiftHeld, ServerPlayer player) {
        if (tag.equals("rr")) {
            roundRobin = !roundRobin;
            setChanged();
        } else {
            super.handleGUIButtonPress(tag, shiftHeld, player);
        }
    }

    @Override
    public RedstoneController<OmnidirectionalHopperBlockEntity> getRedstoneController() {
        return rsController;
    }

    private static final class DropInWorldHandler implements ResourceHandler<ItemResource> {
        private final Level world;
        private final BlockPos pos;
        private final Direction outputDir;

        private DropInWorldHandler(Level world, BlockPos pos, Direction outputDir) {
            this.world = world;
            this.pos = pos.relative(outputDir);
            this.outputDir = outputDir;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemResource getResource(int index) {
            return ItemResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            return 0;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return 64;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return true;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (Block.canSupportCenter(world, pos, outputDir.getOpposite())) {
                return 0;
            }
            // only drop the item if the transaction is actually committed
            new RootCommitJournal(() -> PneumaticCraftUtils.dropItemOnGroundPrecisely(resource.toStack(amount), world,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)).updateSnapshots(transaction);
            return amount;
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    }
}
