package me.desht.pneumaticcraft.common.registry;

import me.desht.pneumaticcraft.api.data.PneumaticCraftTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public class ModToolMaterials {
    public static final ToolMaterial COMPRESSED_IRON = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            550,
            7f,
            2.5f,
            14,
            PneumaticCraftTags.Items.INGOTS_COMPRESSED_IRON
    );
}
