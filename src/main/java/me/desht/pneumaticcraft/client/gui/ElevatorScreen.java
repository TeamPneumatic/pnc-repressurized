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
import me.desht.pneumaticcraft.client.gui.widget.WidgetAnimatedStat;
import me.desht.pneumaticcraft.client.gui.widget.WidgetButtonExtended;
import me.desht.pneumaticcraft.client.gui.widget.WidgetLabel;
import me.desht.pneumaticcraft.client.gui.widget.WidgetTextField;
import me.desht.pneumaticcraft.client.util.GuiUtils;
import me.desht.pneumaticcraft.common.block.entity.elevator.ElevatorBaseBlockEntity;
import me.desht.pneumaticcraft.common.inventory.ElevatorMenu;
import me.desht.pneumaticcraft.common.network.NetworkHandler;
import me.desht.pneumaticcraft.common.network.PacketUpdateTextfield;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import me.desht.pneumaticcraft.lib.Textures;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

import static me.desht.pneumaticcraft.api.misc.Symbols.ARROW_LEFT;
import static me.desht.pneumaticcraft.api.misc.Symbols.ARROW_RIGHT;
import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class ElevatorScreen extends AbstractPneumaticCraftContainerScreen<ElevatorMenu, ElevatorBaseBlockEntity> {
    private WidgetAnimatedStat statusStat;
    private WidgetTextField floorNameField;
    private WidgetLabel noFloorsLabel, floorNumberLabel;
    private WidgetButtonExtended cycleDown, cycleUp;
    private int currentEditedFloor;

    public ElevatorScreen(ElevatorMenu container, Inventory inventoryPlayer, Component displayName) {
        super(container, inventoryPlayer, displayName);
    }

    @Override
    public void init() {
        super.init();

        statusStat = addAnimatedStat(xlate("pneumaticcraft.gui.tab.status"), new ItemStack(ModBlocks.ELEVATOR_BASE.get()), 0xFFFFAA00, false);

        int statHeight = te.floorHeights.length == 0 ? 76 : 56;
        WidgetAnimatedStat floorNameStat = addAnimatedStat(xlate("pneumaticcraft.gui.tab.info.elevator.floorNames"),
                new ItemStack(ModBlocks.ELEVATOR_CALLER.get()), 0xFF005500, false);
        floorNameStat.setMinimumExpandedDimensions(120, statHeight);

        floorNameField = new WidgetTextField(font,6, statHeight - 16, 120);
        floorNameField.setValue(te.getFloorName(currentEditedFloor));
        floorNameField.setResponder(this::updateFloor);

        floorNameStat.addSubWidget(
                floorNameField,
                noFloorsLabel = new WidgetLabel(5, statHeight - 56, xlate("pneumaticcraft.gui.tab.info.elevator.noCallers")).setColor(0xFFFFFFFF),
                floorNumberLabel = new WidgetLabel(65, statHeight - 33, Component.empty()).setAlignment(WidgetLabel.Alignment.CENTRE).setColor(0xFFFFFFFF),
                cycleDown = new WidgetButtonExtended(5, statHeight - 39, 20, 20, ARROW_LEFT, button -> cycleFloor(-1)),
                cycleUp = new WidgetButtonExtended(105, statHeight - 39, 20, 20, ARROW_RIGHT, button -> cycleFloor(1))
        );
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == InputConstants.KEY_ESCAPE) {
            minecraft.player.closeContainer();
        }

        return floorNameField.keyPressed(event)
                || floorNameField.canConsumeInput()
                || super.keyPressed(event);
    }

    private void cycleFloor(int dir) {
        if (te.floorHeights.length > 0) {
            currentEditedFloor += dir;
            if (currentEditedFloor >= te.floorHeights.length) currentEditedFloor = 0;
            else if (currentEditedFloor < 0) currentEditedFloor = te.floorHeights.length - 1;

            floorNameField.setValue(te.getFloorName(currentEditedFloor));
            setFocused(floorNameField);
        }
    }

    private void updateFloor(String floorName) {
        te.setFloorName(currentEditedFloor, floorName);
        sendDelayed(5);
    }

    @Override
    protected void doDelayedAction() {
        NetworkHandler.sendToServer(PacketUpdateTextfield.create(te, currentEditedFloor));
    }

    @Override
    protected Identifier getGuiTexture() {
        return Textures.GUI_ELEVATOR;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float opacity) {
        super.extractBackground(graphics, x, y, opacity);
        super.extractBackground(graphics, x, y, opacity);
    }

    @Override
    public void containerTick() {
        super.containerTick();

        statusStat.setText(getStatusText());
        cycleDown.active = cycleUp.active = te.floorHeights.length > 0;
        noFloorsLabel.visible = te.floorHeights.length == 0;
        floorNumberLabel.visible = te.floorHeights.length > 0;
        floorNameField.active = te.floorHeights.length > 0;
        floorNumberLabel.setMessage(xlate("pneumaticcraft.gui.tab.info.elevator.floorNumber", currentEditedFloor + 1, te.floorHeights.length));
    }

    private List<Component> getStatusText() {
        List<Component> text = new ArrayList<>();

        text.add(xlate("pneumaticcraft.gui.tab.info.elevator.extension",
                PneumaticCraftUtils.roundNumberTo(te.extension, 1)).withStyle(ChatFormatting.BLACK));
        text.add(xlate("pneumaticcraft.gui.tab.info.elevator.maxExtension",
                PneumaticCraftUtils.roundNumberTo(te.getMaxElevatorHeight(), 1)).withStyle(ChatFormatting.BLACK));

        return text;
    }

    @Override
    protected void addWarnings(List<Component> textList) {
        super.addWarnings(textList);
        if (te.getMaxElevatorHeight() == te.extension) {
            textList.addAll(GuiUtils.xlateAndSplit("pneumaticcraft.gui.tab.problems.elevator.fully_extended"));
        }
    }
}
