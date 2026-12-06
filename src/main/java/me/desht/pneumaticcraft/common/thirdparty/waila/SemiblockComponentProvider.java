package me.desht.pneumaticcraft.common.thirdparty.waila;

import me.desht.pneumaticcraft.api.semiblock.IDirectionalSemiblock;
import me.desht.pneumaticcraft.api.semiblock.ISemiBlock;
import me.desht.pneumaticcraft.common.entity.semiblock.AbstractSemiblockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class SemiblockComponentProvider implements IBlockComponentProvider {
    @Override
    public void appendTooltip(ITooltip iTooltip, BlockAccessor blockAccessor, IPluginConfig iPluginConfig) {
        blockAccessor.getServerData().getCompound("semiBlocks").ifPresent(tag -> {
            for (String name : tag.keySet()) {
                try {
                    int entityId = Integer.parseInt(name);
                    ISemiBlock entity = ISemiBlock.byTrackingId(blockAccessor.getLevel(), entityId);
                    if (entity instanceof AbstractSemiblockEntity) {
                        if (!(entity instanceof IDirectionalSemiblock) || ((IDirectionalSemiblock) entity).getSide() == blockAccessor.getSide()) {
                            MutableComponent title = Component.literal("[")
                                    .append(entity.getSemiblockDisplayName()).append("]").withStyle(ChatFormatting.YELLOW);
                            iTooltip.add(title);
                            tag.getCompound(name).ifPresent(nameTag ->
                                    entity.addTooltip(iTooltip::add, blockAccessor.getPlayer(), nameTag, blockAccessor.getPlayer().isShiftKeyDown())
                            );
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        });
    }

    @Override
    public Identifier getUid() {
        return SemiblockDataProvider.ID;
    }
}
