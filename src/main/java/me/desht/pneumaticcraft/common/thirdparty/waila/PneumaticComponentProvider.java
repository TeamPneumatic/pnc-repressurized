package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.entity.IInfoForwarder;
import me.desht.pneumaticcraft.common.heat.HeatUtil;
import me.desht.pneumaticcraft.common.heat.TemperatureData;
import me.desht.pneumaticcraft.common.util.DirectionUtil;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class PneumaticComponentProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        CompoundTag tag = blockAccessor.getServerData();
        BlockEntity te = blockAccessor.getBlockEntity();
        if (te instanceof IInfoForwarder) {
            var res = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompoundOrEmpty("info_pos")).result();
            if (res.isPresent()) {
                te = blockAccessor.getLevel().getBlockEntity(res.get());
            }
        }
        if (te != null) {
            tag.getList("pressure").ifPresent(l -> {
                for (int i = 0; i < l.size(); i++) {
                    l.getList(i).ifPresent(l2 -> {
                        String pressureStr = PneumaticCraftUtils.roundNumberTo(l2.getFloatOr(0, 0f), 2);
                        String dangerPressureStr = PneumaticCraftUtils.roundNumberTo(l2.getFloatOr(1, 0f), 1);
                        iTooltip.add(xlate("pneumaticcraft.gui.tooltip.pressureMax", pressureStr, dangerPressureStr));
                    });
                }
                handleHeatData(iTooltip, tag);
                if (blockAccessor.getPlayer().isShiftKeyDown()) {
                    handleFluidData(iTooltip, tag, blockAccessor.getLevel().registryAccess());
                }
            });
        }
    }

    private void handleFluidData(ITooltip tooltip, CompoundTag tag, HolderLookup.Provider provider) {
        tag.getList("tanks").ifPresent(list -> {
            var regOps = provider.createSerializationContext(NbtOps.INSTANCE);
            for (int i = 0; i < list.size(); i++) {
                final int idx = i;
                list.getCompound(i).flatMap(subTag -> FluidStack.CODEC.parse(regOps, subTag).result())
                        .ifPresent(fluidStack -> {
                            MutableComponent fluidDesc = fluidStack.isEmpty() ?
                                    xlate("pneumaticcraft.gui.misc.empty") :
                                    xlate("pneumaticcraft.message.misc.fluidmB", fluidStack.getAmount()).append(" ").append(fluidStack.getHoverName());
                            tooltip.add(xlate("pneumaticcraft.waila.tank", idx + 1, fluidDesc.copy().withStyle(ChatFormatting.AQUA)));
                        });
            }
        });
    }

    private void handleHeatData(ITooltip tooltip, CompoundTag tag) {
        if (tag.contains("heatData")) {
            TemperatureData tempData = TemperatureData.fromNBT(tag.getCompoundOrEmpty("heatData"));
            if (tempData.isMultisided()) {
                for (Direction face : DirectionUtil.VALUES) {
                    if (tempData.hasData(face)) {
                        tooltip.add(HeatUtil.formatHeatString(face, tempData.getTemperatureAsInt(face)));
                    }
                }
            } else if (tempData.hasData(null)) {
                tooltip.add(HeatUtil.formatHeatString(tempData.getTemperatureAsInt(null)));
            }
        }
    }

    @Override
    public Identifier getUid() {
        return PneumaticDataProvider.ID;
    }
}
