package me.desht.pneumaticcraft.datagen;

import me.desht.pneumaticcraft.api.PneumaticRegistry;
import me.desht.pneumaticcraft.common.registry.ModArmorMaterials;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.function.BiConsumer;

public class ModEquipmentAssetProvider extends EquipmentAssetProvider {
    public ModEquipmentAssetProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        output.accept(ModArmorMaterials.PNEUMATIC_ASSET, EquipmentClientInfo.builder()
                .addHumanoidLayers(PneumaticRegistry.RL("pneumatic"), true)
                .addHumanoidLayers(PneumaticRegistry.RL("pneumatic_secondary"), true)
                .addHumanoidLayers(PneumaticRegistry.RL("pneumatic_eyepiece"), true)
                .addHumanoidLayers(PneumaticRegistry.RL("pneumatic_translucent"), false)
                .build());

        output.accept(ModArmorMaterials.COMPRESSED_IRON_ASSET, onlyHumanoid(ModArmorMaterials.COMPRESSED_IRON_ARMOR.toString()));
    }
}
