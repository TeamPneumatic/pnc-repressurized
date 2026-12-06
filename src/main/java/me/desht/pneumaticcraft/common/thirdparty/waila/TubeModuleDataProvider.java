package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.common.block.PressureTubeBlock;
import me.desht.pneumaticcraft.common.block.entity.tube.PressureTubeBlockEntity;
import me.desht.pneumaticcraft.common.tubemodules.AbstractTubeModule;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

public class TubeModuleDataProvider implements IServerDataProvider<BlockAccessor> {
    public static final Identifier ID = RL("tube_module");

    @Override
    public void appendServerData(CompoundTag compoundTag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof PressureTubeBlockEntity) {
            AbstractTubeModule module = PressureTubeBlock.getFocusedModule(blockAccessor.getLevel(), blockAccessor.getPosition(), blockAccessor.getPlayer());
            if (module != null) {
                compoundTag.put("module", module.writeToNBT(new CompoundTag()));
                compoundTag.putByte("side", (byte) module.getDirection().get3DDataValue());
            }
        }
    }

    @Override
    public Identifier getUid() {
        return ID;
    }
}
