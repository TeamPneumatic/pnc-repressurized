package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.entity.CamouflageableBlockEntity;
import me.desht.pneumaticcraft.common.item.CamoApplicatorItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;
import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class CamoComponentProvider implements IBlockComponentProvider {
    private static final Identifier ID = RL("camo");

    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        BlockEntity te = blockAccessor.getBlockEntity();
        if (te instanceof CamouflageableBlockEntity camo && camo.getCamouflage() != null) {
            net.minecraft.network.chat.Component str = CamoApplicatorItem.getCamoStateDisplayName(camo.getCamouflage());
            iTooltip.add(xlate("pneumaticcraft.waila.camo", str));
        }
    }

    @Override
    public Identifier getUid() {
        return ID;
    }
}
