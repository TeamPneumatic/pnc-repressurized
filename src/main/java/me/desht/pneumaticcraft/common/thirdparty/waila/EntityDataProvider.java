package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.api.PNCCapabilities;
import me.desht.pneumaticcraft.api.semiblock.ISemiBlock;
import me.desht.pneumaticcraft.common.util.IOHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class EntityDataProvider implements IServerDataProvider<EntityAccessor> {
    public static final Identifier ID = RL("entity");

    @Override
    public Identifier getUid() {
        return ID;
    }

    @Override
    public void appendServerData(CompoundTag compoundTag, EntityAccessor accessor) {
        IOHelper.getCapV(accessor.getEntity(), PNCCapabilities.AIR_HANDLER_ENTITY)
                .ifPresent(h -> compoundTag.putFloat("Pressure", h.getPressure()));
        IOHelper.getCapV(accessor.getEntity(), PNCCapabilities.HEAT_EXCHANGER_ENTITY)
                .ifPresent(h -> compoundTag.putFloat("Temperature", h.getTemperatureAsInt()));
        if (accessor instanceof ISemiBlock s) {
            s.serializeNBT(compoundTag, accessor.getEntity().registryAccess());
        }
    }
}
