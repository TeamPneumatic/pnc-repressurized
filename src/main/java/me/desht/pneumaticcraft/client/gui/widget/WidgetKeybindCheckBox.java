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

package me.desht.pneumaticcraft.client.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import me.desht.pneumaticcraft.api.client.pneumatic_helmet.IArmorUpgradeClientHandler;
import me.desht.pneumaticcraft.api.client.pneumatic_helmet.ICheckboxWidget;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.api.pneumatic_armor.IArmorUpgradeHandler;
import me.desht.pneumaticcraft.client.pneumatic_armor.ClientArmorRegistry;
import me.desht.pneumaticcraft.client.pneumatic_armor.upgrade_handler.CoreComponentsClientHandler;
import me.desht.pneumaticcraft.client.render.pneumatic_armor.HUDHandler;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.client.util.GuiUtils;
import me.desht.pneumaticcraft.client.util.KeyModifierUtil;
import me.desht.pneumaticcraft.common.config.subconfig.ArmorFeatureStatus;
import me.desht.pneumaticcraft.common.network.NetworkHandler;
import me.desht.pneumaticcraft.common.network.PacketToggleArmorFeature;
import me.desht.pneumaticcraft.common.network.PacketToggleArmorFeature.FeatureSetting;
import me.desht.pneumaticcraft.common.network.PacketToggleArmorFeatureBulk;
import me.desht.pneumaticcraft.common.pneumatic_armor.ArmorUpgradeRegistry;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonArmorHandler;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonUpgradeHandlers;
import me.desht.pneumaticcraft.common.registry.ModSounds;
import me.desht.pneumaticcraft.common.util.PneumaticCraftUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public class WidgetKeybindCheckBox extends WidgetCheckBox {
    // maps upgrade ID to keybind widget
    private static final Map<Identifier, WidgetKeybindCheckBox> id2checkBox = new HashMap<>();

    private static WidgetKeybindCheckBox coreComponents;

    private final Identifier upgradeID;
    private Identifier ownerUpgradeID = null;
    private boolean isListeningForBinding;
    private Component oldCheckboxText;

    private WidgetKeybindCheckBox(Identifier upgradeID, int x, int y, int color, Consumer<ICheckboxWidget> pressable) {
        super(x, y, color,
                xlate("pneumaticcraft.gui.enableModule", xlate(IArmorUpgradeHandler.getStringKey(upgradeID))),
                pressable);

        this.oldCheckboxText = getMessage();
        this.upgradeID = upgradeID;

        buildTooltip();
    }

    public static WidgetKeybindCheckBox getOrCreate(Identifier upgradeID, int x, int y, int color, Consumer<ICheckboxWidget> pressable) {
        return id2checkBox.computeIfAbsent(upgradeID, id -> {
            WidgetKeybindCheckBox newCheckBox = new WidgetKeybindCheckBox(id, x, y, color, pressable);
            newCheckBox.checked = ArmorFeatureStatus.INSTANCE.isUpgradeEnabled(id);
            KeyMapping keyMapping = ClientArmorRegistry.getInstance().getKeybindingForUpgrade(id);
            if (keyMapping != null && !keyMapping.isUnbound()) {
                KeyDispatcher.in2checkbox.put(InputRecord.forKeyMapping(keyMapping), newCheckBox);
            }
            if (id.equals(CommonUpgradeHandlers.coreComponentsHandler.getID())) {
                // stash this one since it's referenced a lot
                coreComponents = newCheckBox;
            }
            return newCheckBox;
        });
    }

    public static WidgetKeybindCheckBox get(Identifier upgradeID) {
        return id2checkBox.get(upgradeID);
    }

    public static WidgetKeybindCheckBox forUpgrade(IArmorUpgradeHandler<?> handler) {
        return get(handler.getID());
    }

    public static WidgetKeybindCheckBox forUpgrade(IArmorUpgradeClientHandler<?> handler) {
        return get(handler.getID());
    }

    public static WidgetKeybindCheckBox getCoreComponents() {
        return coreComponents;
    }

    @Override
    public ICheckboxWidget withOwnerUpgradeID(Identifier ownerUpgradeID) {
        this.ownerUpgradeID = ownerUpgradeID;
        return this;
    }

    public static boolean isHandlerEnabled(IArmorUpgradeHandler<?> handler) {
        return forUpgrade(handler).checked;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
        int button = event.button();
        if (this.isMouseOver(x, y)) {
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            if (handleClick(x, y, button)) {
                return true;
            } else if (isListeningForBinding) {
                // add a mouse binding
                InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(button);
                updateBinding(input);
                return true;
            }
        }
        return false;
    }

    public boolean handleClick() {
        return handleClick(0, 0, 0);
    }

    private boolean handleClick(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // left click - toggle the active status of the upgrade

            if (!coreComponents.checked && this != coreComponents) {
                return true;
            }

            CommonArmorHandler commonArmorHandler = CommonArmorHandler.getHandlerForPlayer();
            IArmorUpgradeHandler<?> entry = ArmorUpgradeRegistry.getInstance().getUpgradeEntry(upgradeID);
            IArmorUpgradeHandler<?> ownerEntry = ArmorUpgradeRegistry.getInstance().getUpgradeEntry(ownerUpgradeID);

            if (!checked) {
                // require armor to be ready to switch on a feature (but always allow switching off)
                // for main control: entry != null, ownerEntry == null
                // for sub-control: entry == null, ownerEntry != null
                if (entry != null) {
                    if (this != coreComponents && !commonArmorHandler.isArmorReady(entry.getEquipmentSlot())) return true;
                } else if (ownerEntry != null && !commonArmorHandler.isArmorReady(ownerEntry.getEquipmentSlot())) {
                    return true;
                }
            }

            // left click - usual toggle action
            super.onClick(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(button, 0)), false);

            ArmorFeatureStatus.INSTANCE.setUpgradeEnabled(upgradeID, checked);
            ArmorFeatureStatus.INSTANCE.saveIfChanged();

            if (entry != null) {
                EquipmentSlot slot = entry.getEquipmentSlot();
                byte idx = (byte) entry.getIndex();
                if (commonArmorHandler.isUpgradeInserted(slot, idx)) {
                    toggleUpgrade(commonArmorHandler, slot, idx);
                }
            }
            if (this == coreComponents) {
                toggleAllUpgrades(commonArmorHandler);
            }
            return true;
        } else if (button == 1) {
            // right click - update or clear key binding
            if (Minecraft.getInstance().hasShiftDown()) {
                updateBinding(InputConstants.UNKNOWN);
            } else {
                isListeningForBinding = !isListeningForBinding;
                buildTooltip();
                if (isListeningForBinding) {
                    oldCheckboxText = getMessage();
                    setMessage(xlate("pneumaticcraft.gui.setKeybind").withStyle(ChatFormatting.YELLOW));
                } else {
                    setMessage(oldCheckboxText);
                }
            }
            return true;
        }
        return false;
    }

    private void toggleUpgrade(CommonArmorHandler commonArmorHandler, EquipmentSlot slot, byte idx) {
        // set the on/off state for this upgrade on both client and server
        NetworkHandler.sendToServer(new PacketToggleArmorFeature(new FeatureSetting(slot, idx, coreComponents.checked && checked)));
        commonArmorHandler.setUpgradeEnabled(slot, idx, coreComponents.checked && checked);
        HUDHandler.getInstance().addFeatureToggleMessage(IArmorUpgradeHandler.getStringKey(upgradeID), checked);
    }

    private void toggleAllUpgrades(CommonArmorHandler commonArmorHandler) {
        // master switch has been clicked: toggle on/off *all* installed upgrades on both client and server
        List<FeatureSetting> features = new ArrayList<>();
        ArmorUpgradeRegistry.getInstance().entries().forEach(entry -> {
            boolean state = coreComponents.checked && WidgetKeybindCheckBox.forUpgrade(entry).checked;
            byte idx = (byte) entry.getIndex();
            features.add(new FeatureSetting(entry.getEquipmentSlot(), idx, state));
            commonArmorHandler.setUpgradeEnabled(entry.getEquipmentSlot(), idx, state);
        });
        NetworkHandler.sendToServer(new PacketToggleArmorFeatureBulk(features));
        if (checked) {
            // force pressure stat to recalc its layout (just using .reset() isn't enough)
            ClientArmorRegistry.getInstance()
                    .getClientHandler(CommonUpgradeHandlers.coreComponentsHandler, CoreComponentsClientHandler.class)
                    .onResolutionChanged();
        } else {
            ClientUtils.getClientPlayer().playSound(ModSounds.MINIGUN_STOP.get(), 1f, 0.5f);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (isListeningForBinding) {
            InputConstants.Key input = InputConstants.Type.KEYSYM.getOrCreate(keyCode);
            if (!KeyModifier.isKeyCodeModifier(input)) {
                updateBinding(input);
            }
            return true;
        }
        return false;
    }

    private void buildTooltip() {
        KeyMapping keyBinding = ClientArmorRegistry.getInstance().getKeybindingForUpgrade(upgradeID);
        String k = IArmorUpgradeHandler.getStringKey(upgradeID) + ".desc";
        if (keyBinding == null && !I18n.exists(k)) {
            setTooltip(null);
            return;
        }

        List<Component> l = new ArrayList<>();
        if (I18n.exists(k)) {
            l.addAll(GuiUtils.xlateAndSplit(k));
        }
        if (keyBinding != null) {
            l.add(xlate("pneumaticcraft.gui.keybindBoundKey", ClientUtils.translateKeyBind(keyBinding)).withStyle(ChatFormatting.GOLD));
            if (!isListeningForBinding) {
                l.add(xlate("pneumaticcraft.gui.keybindRightClickToSet").withStyle(ChatFormatting.GRAY));
                if (keyBinding.getKey().getValue() != InputConstants.UNKNOWN.getValue()) {
                    l.add(xlate("pneumaticcraft.gui.keybindShiftRightClickToClear").withStyle(ChatFormatting.GRAY));
                }
            }
        }

        setTooltip(Tooltip.create(PneumaticCraftUtils.combineComponents(l)));
    }

    /**
     * Update the key/mouse binding for this checkbox.
     *
     * @param input the new input binding, or InputMappings.INPUT_INVALID to clear the binding
     */
    private void updateBinding(InputConstants.Key input) {
        isListeningForBinding = false;
        KeyMapping mapping = ClientArmorRegistry.getInstance().getKeybindingForUpgrade(upgradeID);
        if (mapping != null) {
            KeyModifier mod = input == InputConstants.UNKNOWN ? KeyModifier.NONE : KeyModifierUtil.oneModifierAtMost();
            mapping.setKeyModifierAndCode(mod, input);
            mapping.setKey(input);
            Minecraft.getInstance().options.save();
            KeyMapping.resetMapping();
            KeyDispatcher.updateBinding(mapping, this);
            ClientUtils.getClientPlayer().playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0f, input == InputConstants.UNKNOWN ? 0.5f :1.0f);
        }
        setMessage(oldCheckboxText);
        buildTooltip();
    }

    @Override
    public Identifier getUpgradeId() {
        return upgradeID;
    }

    @EventBusSubscriber(modid = Names.MOD_ID, value = Dist.CLIENT)
    public static class KeyDispatcher {
        // maps key value + modifier to keybind widget
        private static final Map<InputRecord, WidgetKeybindCheckBox> in2checkbox = new HashMap<>();

        @SubscribeEvent
        public static void onKeyPress(InputEvent.Key event) {
            if (Minecraft.getInstance().screen == null && event.getAction() == GLFW.GLFW_PRESS) {
                handleInput(InputConstants.Type.KEYSYM.getOrCreate(event.getKey()), KeyModifierUtil.oneModifierAtMost(event.getModifiers()));
            }
        }

        @SubscribeEvent
        public static void onMouseClick(InputEvent.MouseButton.Post event) {
            if (Minecraft.getInstance().screen == null && event.getAction() == GLFW.GLFW_PRESS) {
                handleInput(InputConstants.Type.MOUSE.getOrCreate(event.getButton()), KeyModifierUtil.oneModifierAtMost(event.getModifiers()));
            }
        }

        @SubscribeEvent
        public static void onScreenClosed(ScreenEvent.Closing event) {
            if (event.getScreen() instanceof KeyBindsScreen) {
                // if key binds are changed the vanilla way, ensure all locally cached mappings are updated for consistency
                in2checkbox.clear();
                ClientArmorRegistry.getInstance().allClientHandlers().forEach(handler -> {
                    KeyMapping mapping = ClientArmorRegistry.getInstance().getKeybindingForUpgrade(handler.getID());
                    WidgetKeybindCheckBox cb = id2checkBox.get(handler.getID());
                    if (mapping != null && cb != null) {
                        updateBinding(mapping, cb);
                        cb.buildTooltip();
                    }
                });
            }
        }

        private static void handleInput(InputConstants.Key key, KeyModifier modifier) {
            if (key.getValue() != -1) {
                WidgetKeybindCheckBox cb = in2checkbox.get(InputRecord.forKey(key, modifier));
                if (cb != null) {
                    cb.handleClick();
                }
            }
        }

        private static void updateBinding(KeyMapping mapping, WidgetKeybindCheckBox widget) {
            in2checkbox.values().remove(widget);
            if (mapping.getKey().getValue() != -1) {
                in2checkbox.put(InputRecord.forKeyMapping(mapping), widget);
            }
        }
    }

    private record InputRecord(InputConstants.Key key, KeyModifier modifier, InputConstants.Type type) {
        private static InputRecord forKeyMapping(KeyMapping keyMapping) {
            return new InputRecord(keyMapping.getKey(), keyMapping.getKeyModifier(), keyMapping.getKey().getType());
        }

        private static InputRecord forKey(InputConstants.Key key, KeyModifier modifier) {
            return new InputRecord(key, modifier, key.getType());
        }
    }
}
