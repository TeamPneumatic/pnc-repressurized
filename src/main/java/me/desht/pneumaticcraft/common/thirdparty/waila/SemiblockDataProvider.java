package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.semiblock.SemiblockTracker;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class SemiblockDataProvider implements IServerDataProvider<BlockAccessor> {
    public static final Identifier ID = RL("semiblock");

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        CompoundTag tag = new CompoundTag();
        SemiblockTracker.getInstance().getAllSemiblocks(blockAccessor.getLevel(), blockAccessor.getBlockEntity().getBlockPos())
                .forEach((semiBlock) -> {
                    NonNullList<ItemStack> drops = semiBlock.getDrops();
                    if (!drops.isEmpty()) {
                        tag.put(Integer.toString(semiBlock.getTrackingId()), semiBlock.serializeNBT(new CompoundTag(), blockAccessor.getLevel().registryAccess()));
                    }
                });
        compoundTag.put("semiBlocks", tag);
    }

    @Override
    public Identifier getUid() {
        return ID;
    }
}
