package me.desht.pneumaticcraft.mixin.accessors;

import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(VillagerTrade.class)
public interface VillagerTradeAccess {
    @Accessor
    List<LootItemFunction> getGivenItemModifiers();
}
