package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.entity.IRedstoneControl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class RedstoneControlComponentProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        CompoundTag tag = blockAccessor.getServerData();

        tag.getInt("redstoneMode").ifPresent(mode -> {
            if (blockAccessor.getBlockEntity() instanceof IRedstoneControl<?> rc) {
                iTooltip.add(rc.getRedstoneController().getDescription(mode));
            }
        });
    }

    @Override
    public Identifier getUid() {
        return RedstoneControlDataProvider.ID;
    }
}
