package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.api.PNCCapabilities;
import me.desht.pneumaticcraft.api.tileentity.IAirHandlerMachine;
import me.desht.pneumaticcraft.common.block.entity.IInfoForwarder;
import me.desht.pneumaticcraft.common.heat.TemperatureData;
import me.desht.pneumaticcraft.common.util.DirectionUtil;
import me.desht.pneumaticcraft.common.util.IOHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import java.util.LinkedHashSet;
import java.util.Set;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class PneumaticDataProvider implements IServerDataProvider<BlockAccessor> {
    public static final Identifier ID = RL("pneumatic");

    @Override
    public Identifier getUid() {
        return ID;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        BlockEntity beInfo;
        if (blockAccessor.getBlockEntity() instanceof IInfoForwarder forwarder) {
            beInfo = forwarder.getInfoBlockEntity();
            if (beInfo != null) {
                compoundTag.put("info_pos", BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, beInfo.getBlockPos()).getOrThrow());
            }
        } else {
            beInfo = blockAccessor.getBlockEntity();
        }
        if (beInfo != null) {
            Set<IAirHandlerMachine> machines = new LinkedHashSet<>();
            IOHelper.getCap(beInfo, PNCCapabilities.AIR_HANDLER_MACHINE, null).ifPresent(machines::add);
            for (Direction dir : DirectionUtil.VALUES) {
                IOHelper.getCap(beInfo, PNCCapabilities.AIR_HANDLER_MACHINE, dir).ifPresent(machines::add);
            }
            compoundTag.put("pressure", Util.make(new ListTag(), t -> {
                for (var machine : machines) {
                    t.add(Util.make(new ListTag(), t2 -> {
                        t2.add(FloatTag.valueOf(machine.getPressure()));
                        t2.add(FloatTag.valueOf(machine.getDangerPressure()));
                    }));
                }
            }));

            if (IOHelper.getCap(beInfo, PNCCapabilities.HEAT_EXCHANGER_BLOCK, null).isPresent()) {
                compoundTag.put("heatData", TemperatureData.forBlockEntity(beInfo).toNBT());
            }

            IOHelper.getCap(beInfo, Capabilities.Fluid.BLOCK, null).ifPresent(h -> {
                ListTag list = new ListTag();
                var regOps = blockAccessor.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                for (int i = 0; i < h.size(); i++) {
                    FluidStack.CODEC.encodeStart(regOps, h.getResource(i).toStack(h.getAmountAsInt(i))).result().ifPresent(list::add);
                }
                compoundTag.put("tanks", list);
            });
        }
    }
}
