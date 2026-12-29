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

package me.desht.pneumaticcraft.common.config;

import me.desht.pneumaticcraft.api.drone.IProgWidget;
import me.desht.pneumaticcraft.client.pneumatic_armor.ComponentInit;
import me.desht.pneumaticcraft.common.registry.ModItems;
import me.desht.pneumaticcraft.lib.Log;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.util.Lazy;

public class ConfigHelper {
    public static ClientConfig client() {
        return ConfigHolder.client;
    }

    public static CommonConfig common() {
        return ConfigHolder.common;
    }

    static final Lazy<Item> PLASTIC_ITEM = Lazy.of(ConfigHelper::computePlasticItem);

    private static Item computePlasticItem() {
        String idStr = ConfigHolder.common.recipes.plasticSolidificationItem.get();
        try {
            Identifier itemId = Identifier.parse(idStr);
            return BuiltInRegistries.ITEM.getOptional(itemId).orElseThrow();
        } catch (Exception e) {
            Log.error("invalid or unknown item ID {}", idStr);
            return ModItems.PLASTIC.get();
        }
    }

    public static void setProgrammerDifficulty(IProgWidget.WidgetDifficulty difficulty) {
        ConfigHolder.client.general.programmerDifficulty.set(difficulty);
        ConfigHolder.saveClient();
    }

    public static void setGuiRemoteGridSnap(boolean snap) {
        ConfigHolder.client.general.guiRemoteGridSnap.set(snap);
        ConfigHolder.saveClient();
    }

    public static void updateCoordTracker(boolean pathEnabled, boolean wirePath, boolean xRayEnabled, ClientConfig.PathUpdateSetting pathUpdateSetting) {
        ConfigHolder.client.armor.pathEnabled.set(pathEnabled);
        ConfigHolder.client.armor.wirePath.set(wirePath);
        ConfigHolder.client.armor.xRayEnabled.set(xRayEnabled);
        ConfigHolder.client.armor.pathUpdateSetting.set(pathUpdateSetting);
        ConfigHolder.saveClient();
    }

    public static void setShowPressureNumerically(boolean numeric) {
        ConfigHolder.client.armor.showPressureNumerically.set(numeric);
        ConfigHolder.saveClient();
    }

    public static void setShowEnchantGlint(boolean show) {
        ConfigHolder.client.armor.showEnchantGlint.set(show);
        ConfigHolder.saveClient();
    }

    public static void setComponentInit(ComponentInit when) {
        ConfigHolder.client.armor.componentInitMessages.set(when);
        ConfigHolder.saveClient();
    }

    public static Item getPlasticSolidificationItem() {
        return PLASTIC_ITEM.get();
    }
}
