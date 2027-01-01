package me.desht.pneumaticcraft.common.thirdparty.guideme;

import guideme.Guides;
import guideme.GuidesCommon;
import guideme.PageAnchor;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.common.thirdparty.IDocsProvider;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public class GuideMEAccess {
    public static ItemStackTemplate makeGuideBookTemplate() {
        // TODO a bit hacky, but Guides.createGuideItem() makes an ItemStack which is no good for datagen
        //  - ideally need a Guides.createGuideItemTemplate()
        Item guide = BuiltInRegistries.ITEM.getValue(Identifier.parse("guideme:guide"));
        var comp = (DataComponentType<Identifier>) BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(Identifier.parse("guideme:guide_id"));

        return new ItemStackTemplate(guide, DataComponentPatch.builder().set(comp, IDocsProvider.PNC_BOOK).build());
    }

    public static ItemStack makeGuideBook() {
        return Guides.createGuideItem(IDocsProvider.PNC_BOOK);
    }

    static void openPage(Identifier pageId) {
        GuidesCommon.openGuide(ClientUtils.getClientPlayer(), IDocsProvider.PNC_BOOK, PageAnchor.page(pageId.withPath(p -> p + ".md")));
    }
}
