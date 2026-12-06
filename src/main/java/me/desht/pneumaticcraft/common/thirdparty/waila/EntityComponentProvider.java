package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.api.semiblock.ISemiBlock;
import me.desht.pneumaticcraft.common.heat.HeatUtil;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class EntityComponentProvider implements IEntityComponentProvider {
    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        entityAccessor.getServerData().getFloat("Pressure").ifPresent(pressure ->
                iTooltip.add(xlate("pneumaticcraft.gui.tooltip.pressure", PneumaticCraftUtils.roundNumberTo(pressure, 1)))
        );
        entityAccessor.getServerData().getInt("Temperature").ifPresent(temperature ->
                iTooltip.add(HeatUtil.formatHeatString(temperature))
        );
        if (entityAccessor.getEntity() instanceof ISemiBlock semiBlock) {
            semiBlock.addTooltip(iTooltip::add, entityAccessor.getPlayer(), entityAccessor.getServerData(), entityAccessor.getPlayer().isShiftKeyDown());
            BlockPos pos = semiBlock.getBlockPos();
            BlockState state = entityAccessor.getLevel().getBlockState(pos);
            iTooltip.add(state.getBlock().getName().withStyle(ChatFormatting.YELLOW));
        }
    }

    @Override
    public Identifier getUid() {
        return EntityDataProvider.ID;
    }
}
