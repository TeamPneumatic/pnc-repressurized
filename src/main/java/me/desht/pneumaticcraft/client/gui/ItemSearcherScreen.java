/*
 * This file is part of pnc-repressurized.
 *
 *     pnc-repressurized is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     pnc-repressurized is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with pnc-repressurized.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.desht.pneumaticcraft.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import me.desht.pneumaticcraft.client.gui.pneumatic_armor.ArmorMainScreen;
import me.desht.pneumaticcraft.client.gui.widget.WidgetTextField;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.common.inventory.ItemSearcherMenu;
import me.desht.pneumaticcraft.common.inventory.handler.BaseItemStackHandler;
import me.desht.pneumaticcraft.common.registry.ModItems;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import me.desht.pneumaticcraft.lib.Textures;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag.Default;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class ItemSearcherScreen extends AbstractContainerScreen<ItemSearcherMenu> {
    private static final Identifier GUI_TEXTURE = Textures.GUI_ITEM_SEARCHER;
    private static final int SEARCH_SLOT = 48;

    private static List<SearchEntry> cachedSearchEntries;

    private final BaseItemStackHandler inventory = new BaseItemStackHandler(49);  // 6 * 8 slots, plus the selected item
    private final Screen parentScreen;
    // Amount scrolled in Creative mode inventory (0 = top, 1 = bottom)
    private double currentScroll;
    // True if the scrollbar is being dragged
    private boolean isScrolling;
    // True if the left mouse button was held down last time drawScreen was called.
    private EditBox searchField;
    private Rect2i scrollArea;
    private String lastSearch = "";
    private int updateCounter = 0;
    private long lastClickTime = 0L;

    public ItemSearcherScreen(ItemSearcherMenu container, Inventory playerInventory, Component displayString) {
        super(container, playerInventory, displayString, 176, 176);
        parentScreen = Minecraft.getInstance().screen;
        container.init(this);
    }

    @Nonnull
    public ItemStack getSearchStack() {
        return inventory.getStackInSlot(SEARCH_SLOT);
    }

    public void setSearchStack(@Nonnull ItemStack stack) {
        inventory.setStackInSlot(SEARCH_SLOT, stack);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type) {
        if (slot != null) {
            if (slot.index == SEARCH_SLOT) {
                slot.set(ItemStack.EMPTY);
            } else {
                long now = Util.getMillis();
                if (now - lastClickTime < 250 && ItemStack.isSameItemSameComponents(getSearchStack(), slot.getItem())) {
                    onClose();
                } else {
                    inventory.setStackInSlot(SEARCH_SLOT, slot.getItem());
                }
                lastClickTime = now;
            }
        }
    }

    /**
     * Adds the buttons (and other controls) to the screen in question.
     */
    @Override
    public void init() {
        super.init();

        searchField = new WidgetTextField(font, leftPos + 8, topPos + 35, 89);
        searchField.setMaxLength(15);
        searchField.setBordered(true);
        searchField.setVisible(true);
        searchField.setTextColor(0xFFFFFFFF);
        searchField.setResponder(s -> textFieldResponder());
        addRenderableWidget(searchField);
        setFocused(searchField);

        scrollArea = new Rect2i(leftPos + 156, topPos + 52, 14, 108);

        updateCreativeSearch();
    }

    private void textFieldResponder() {
        if (!searchField.getValue().equals(lastSearch)) {
            updateCounter = 5;
        }
        lastSearch = searchField.getValue();
    }

    @Override
    public void onClose() {
        if (parentScreen != null) {
            ClientUtils.closeContainerGui(parentScreen);
        } else {
            super.onClose();
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();

        if (updateCounter > 0 && --updateCounter == 0) {
            updateCreativeSearch();
        }

        if (parentScreen instanceof ArmorMainScreen
                && minecraft.player.getItemBySlot(EquipmentSlot.HEAD).getItem() != ModItems.PNEUMATIC_HELMET.get()) {
            onClose();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) {
            onClose();
        }
        return !searchField.keyPressed(event)
                && searchField.canConsumeInput() || super.keyPressed(event);
    }

    private Stream<SearchEntry> getSearchEntries() {
        if (cachedSearchEntries == null) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {  // should always be the case at this point
                CreativeModeTabs.tryRebuildTabContents(player.connection.enabledFeatures(), Minecraft.getInstance().options.operatorItemsTab().get(), player.level().registryAccess());
            }
            cachedSearchEntries = CreativeModeTabs.searchTab().getDisplayItems().stream()
                    .map(SearchEntry::new)
                    .toList();
        }
        return cachedSearchEntries.stream();
    }

    private void updateCreativeSearch() {
        menu.itemList.clear();

        String s = searchField.getValue().toLowerCase();

        List<ItemStack> applicableEntries = getSearchEntries()
                .filter(entry -> entry.test(s))
                .map(entry -> entry.stack)
                .toList();

        menu.itemList.addAll(applicableEntries);

        currentScroll = 0.0F;
        menu.scrollTo(0.0F);
    }

    private boolean needsScrollBars() {
        return menu.hasMoreThan1PageOfItemsInList();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dirX, double dirY) {
        if (dirY != 0 && needsScrollBars()) {
            int j = menu.itemList.size() / 9 - 5 + 1;
            float i = dirY > 0 ? 1f : -1f;
            currentScroll = Mth.clamp(currentScroll - i / j, 0.0, 1.0);
            menu.scrollTo(currentScroll);
            return true;
        }
        return super.mouseScrolled(x, y, dirX, dirY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        isScrolling = button == 0 && needsScrollBars() && scrollArea.contains((int)mouseX, (int)mouseY);
        if (isScrolling) {
            scrollTo(mouseY);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseY = event.y();
        if (isScrolling) {
            scrollTo(mouseY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    private void scrollTo(double mouseY) {
        currentScroll = (mouseY - scrollArea.getY()) / scrollArea.getHeight();
        currentScroll = Mth.clamp(currentScroll, 0F, 1F);
        menu.scrollTo(currentScroll);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        isScrolling = false;

        return super.mouseReleased(event);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int par1, int par2) {
        graphics.text(font, xlate("pneumaticcraft.armor.upgrade.search"), 5, 5, 0xFF404040, false);
        graphics.text(font, xlate("pneumaticcraft.gui.progWidget.itemFilter.filterLabel"), 8, 25, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int par2, int par3, float par1) {
        super.extractBackground(graphics, par2, par3, par1);
        int xStart = (width - imageWidth) / 2;
        int yStart = (height - imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, xStart, yStart, 0, 0, imageWidth, imageHeight, 256, 256);

        int x = scrollArea.getX();
        int y1 = scrollArea.getY();
        int y2 = y1 + scrollArea.getHeight();

        graphics.blit(RenderPipelines.GUI_TEXTURED, Textures.WIDGET_VERTICAL_SCROLLBAR, x, y1 + (int) ((y2 - y1 - 17) * currentScroll), (needsScrollBars() ? 0 : 12), 0, 12, 15, 26, 15);

    }

    public ResourceHandler<ItemResource> getInventory() {
        return inventory;
    }
    
    public class SearchEntry implements Predicate<String> {
        public final ItemStack stack;
        private final String tooltip;
        
        SearchEntry(ItemStack stack) {
            this.stack = stack;

            List<String> l;
            try {
                l = stack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player, minecraft.options.advancedItemTooltips ? Default.ADVANCED : Default.NORMAL).stream()
                        .map(Component::getString)
                        .collect(Collectors.toList());
            } catch (Exception ignored) {
                // it's possible some modded item could have a buggy addInformation() implementation
                l = Collections.emptyList();
            }
            tooltip = StringUtils.join(l, "\n").toLowerCase();
        }
        
        @Override
        public boolean test(String searchString) {
            if (searchString.startsWith("@")) {
                Identifier id = PneumaticCraftUtils.getRegistryName(stack.getItem()).orElse(Identifier.withDefaultNamespace("none"));
                return id.getNamespace().startsWith(searchString.substring(1));
            } else if (searchString.startsWith("#")) {
                Identifier id = Identifier.tryParse(searchString.substring(1));
                return id != null && stack.is(TagKey.create(Registries.ITEM, id));
            } else {
                return tooltip.contains(searchString);
            }
        }
    }
}
