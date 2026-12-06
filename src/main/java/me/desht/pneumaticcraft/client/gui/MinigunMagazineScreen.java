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

import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.client.util.GuiUtils;
import me.desht.pneumaticcraft.common.block.entity.AbstractPneumaticCraftBlockEntity;
import me.desht.pneumaticcraft.common.inventory.MinigunMagazineMenu;
import me.desht.pneumaticcraft.common.item.minigun.MinigunItem;
import me.desht.pneumaticcraft.common.network.PacketGuiButton;
import me.desht.pneumaticcraft.common.registry.ModItems;
import me.desht.pneumaticcraft.lib.Textures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class MinigunMagazineScreen extends AbstractPneumaticCraftContainerScreen<MinigunMagazineMenu, AbstractPneumaticCraftBlockEntity> implements IExtraGuiHandling {
    private int lockedSlot = -1;

    public MinigunMagazineScreen(MinigunMagazineMenu container, Inventory inv, Component displayString) {
        super(container, inv, displayString);
    }

    @Override
    public void init() {
        super.init();

        addInfoTab(GuiUtils.xlateAndSplit("gui.tooltip.item.pneumaticcraft.minigun"));
        addAnimatedStat(xlate("pneumaticcraft.gui.tab.minigun.slotInfo.title"), new ItemStack(ModItems.GUN_AMMO.get()), 0xFF0080C0, true)
                .setText(GuiUtils.xlateAndSplit("pneumaticcraft.gui.tab.minigun.slotInfo", ClientUtils.translateKeyBind(Minecraft.getInstance().options.keyPickItem)));
    }

    @Override
    protected Identifier getGuiTexture() {
        return Textures.GUI_MINIGUN_MAGAZINE;
    }

    @Override
    protected boolean shouldAddProblemTab() {
        return false;
    }

    @Override
    public void containerTick() {
        super.containerTick();

        ItemStack gunStack = Minecraft.getInstance().player.getItemInHand(menu.getHand());
        if (gunStack.getItem() instanceof MinigunItem) {
            lockedSlot = MinigunItem.getLockedSlot(gunStack);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClicked) {
        if (event.button() == 2) {
            // middle mouse button to lock/unlock a slot
            // we can't check for "mouse pick" action in the MinigunMagazineMenu because that only works in creative mode
            int slot = findAmmoSlot(event.x(), event.y());
            if (slot >= 0) {
                ClientPacketDistributor.sendToServer(new PacketGuiButton("toggle_lock:" + slot));
                ClientUtils.getClientPlayer().playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.0f);
                return true;
            }
        }

        return super.mouseClicked(event, doubleClicked);
    }

    @Override
    public void drawExtras(ScreenEvent.Render.Foreground event) {
        if (lockedSlot >= 0) {
            // highlight the locked slot with a semitransparent green tint
            int minX = 26 + (lockedSlot % 2) * 18;
            int minY = 26 + (lockedSlot / 2) * 18;

            event.getGuiGraphics().fill(minX, minY, minX + 16, minY + 16, 0x3200D000);
            event.getGuiGraphics().horizontalLine(minX, minX + 16, minY, 0xFF00D000);
            event.getGuiGraphics().horizontalLine(minX, minX + 16, minY + 16, 0xFF00D000);
            event.getGuiGraphics().verticalLine(minX, minY, minY + 16, 0xFF00D000);
            event.getGuiGraphics().verticalLine(minX + 16, minY, minY + 16, 0xFF00D000);
        }
    }

    private int findAmmoSlot(double mouseX, double mouseY) {
        for (int i = 0; i < MinigunItem.MAGAZINE_SIZE && i < menu.slots.size(); ++i) {
            Slot slot = menu.slots.get(i);
            if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY) && slot.isActive()) {
                return i;
            }
        }

        return -1;
    }
}
