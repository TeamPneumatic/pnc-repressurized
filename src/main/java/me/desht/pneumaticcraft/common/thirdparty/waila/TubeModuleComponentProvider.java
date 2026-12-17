package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import me.desht.pneumaticcraft.common.tubemodules.AbstractTubeModule;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

public class TubeModuleComponentProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        if (blockAccessor.getBlockEntity() instanceof PressureTubeBlockEntity tube) {
            CompoundTag tubeTag = blockAccessor.getServerData();
            tubeTag.getByte("side").ifPresent(side -> {
                AbstractTubeModule module = tube.getModule(Direction.from3DDataValue(side));
                if (module != null) {
                    tubeTag.getCompound("module").ifPresent(nbt -> {
                        module.readFromNBT(nbt);
                        List<Component> l = new ArrayList<>();
                        module.addInfo(l);
                        l.forEach(iTooltip::add);
                    });
                }
            });
        }
    }

    @Override
    public Identifier getUid() {
        return TubeModuleDataProvider.ID;
    }
}
