package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.entity.IRedstoneControl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class RedstoneControlDataProvider implements IServerDataProvider<BlockAccessor> {
    public static final Identifier ID = RL("redstone");

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof IRedstoneControl<?> rc) {
            compoundTag.putInt("redstoneMode", rc.getRedstoneMode());
        }
    }

    @Override
    public Identifier getUid() {
        return ID;
    }
}
