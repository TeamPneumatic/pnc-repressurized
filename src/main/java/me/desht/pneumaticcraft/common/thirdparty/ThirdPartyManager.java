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

package me.desht.pneumaticcraft.common.thirdparty;

import me.desht.pneumaticcraft.common.config.ConfigHelper;
import me.desht.pneumaticcraft.common.config.subconfig.ThirdPartyConfig;
import me.desht.pneumaticcraft.common.thirdparty.cofhcore.CoFHCore;
import me.desht.pneumaticcraft.common.thirdparty.computercraft.ComputerCraft;
import me.desht.pneumaticcraft.common.thirdparty.curios.Curios;
import me.desht.pneumaticcraft.common.thirdparty.ffs.FTBFilterSystem;
import me.desht.pneumaticcraft.common.thirdparty.ftbteams.FTBTeams;
import me.desht.pneumaticcraft.common.thirdparty.guideme.GuideME;
import me.desht.pneumaticcraft.common.thirdparty.patchouli.Patchouli;
import me.desht.pneumaticcraft.common.thirdparty.theoneprobe.TheOneProbe;
import me.desht.pneumaticcraft.lib.Log;
import me.desht.pneumaticcraft.lib.ModIds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

import java.util.*;
import java.util.function.Supplier;

public enum ThirdPartyManager {
    INSTANCE;

    private static final GenericIntegrationHandler GENERIC = new GenericIntegrationHandler();

    // for those mods which initialise implicitly (generally annotation-based)
    private static final IThirdParty IMPLICIT_INIT = new IThirdParty() {};

    private final List<IThirdParty> thirdPartyMods = new ArrayList<>();
    private Map<String, IDocsProvider> docsProviders = new HashMap<>();
    private ITemperatureProvider temperatureProvider = ITemperatureProvider.None.INSTANCE;
    private final Map<ModType, List<IThirdParty>> loadedModTypes = new EnumMap<>(ModType.class);

    public static ThirdPartyManager instance() {
        return INSTANCE;
    }

    public IDocsProvider getDocsProvider() {
        String docsMod = ConfigHelper.common().integration.docsMod.get();
        return docsProviders.getOrDefault(docsMod, IDocsProvider.None.INSTANCE);
    }

    public ITemperatureProvider getTemperatureProvider() {
        return temperatureProvider;
    }

    private void discoverMods() {
        Map<String, Supplier<? extends IThirdParty>> thirdPartyClasses = new HashMap<>();
        try {
            thirdPartyClasses.put(ModIds.COMPUTERCRAFT, ComputerCraft::new);
            thirdPartyClasses.put(ModIds.WAILA, () -> IMPLICIT_INIT);
            thirdPartyClasses.put(ModIds.TOP, TheOneProbe::new);
            thirdPartyClasses.put(ModIds.CURIOS, Curios::new);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.BOTANIA, Botania::new);
            thirdPartyClasses.put(ModIds.PATCHOULI, Patchouli::new);
            thirdPartyClasses.put(ModIds.JEI, () -> IMPLICIT_INIT);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.IMMERSIVE_ENGINEERING, ImmersiveEngineering::new);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.MEKANISM, Mekanism::new);
            thirdPartyClasses.put(ModIds.AE2, () -> IMPLICIT_INIT);
            thirdPartyClasses.put(ModIds.COFH_CORE, CoFHCore::new);
            thirdPartyClasses.put(ModIds.CRAFTTWEAKER, () -> IMPLICIT_INIT);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.GAMESTAGES, Gamestages::new);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.CREATE, Create::new);
            thirdPartyClasses.put(ModIds.FUSION, Fusion::new);
            thirdPartyClasses.put(ModIds.FFS, FTBFilterSystem::new);
            thirdPartyClasses.put(ModIds.FTB_TEAMS, FTBTeams::new);
            thirdPartyClasses.put(ModIds.GUIDEME, GuideME::new);
            // TODO 26.1 integration
//          thirdPartyClasses.put(ModIds.COLD_SWEAT, ColdSweat::new);

            // these were supported in 1.12.2 and may or may not come back...

//            thirdPartyClasses.put(ModIds.BUILDCRAFT, BuildCraft.class);
//            thirdPartyClasses.put(ModIds.IGWMOD, IGWMod.class);
//            if (!ModList.get().isLoaded(ModIds.COMPUTERCRAFT)) {
//                thirdPartyClasses.put(ModIds.OPEN_COMPUTERS, OpenComputers.class);
//            }
//            thirdPartyClasses.put(ModIds.FORESTRY, Forestry.class);
//            thirdPartyClasses.put(ModIds.EIO, EnderIO.class);
//            thirdPartyClasses.put(ModIds.INDUSTRIALCRAFT, IC2.class);
//            thirdPartyClasses.put(ModIds.THAUMCRAFT, Thaumcraft.class);
//            thirdPartyClasses.put(ModIds.BAUBLES, Baubles.class);
//            thirdPartyClasses.put(ModIds.TOUGH_AS_NAILS, ToughAsNails.class);
        } catch (Throwable e) {
            Log.error("A class loader loaded a class where we didn't expect it to do so! Please report, as third party content is broken.");
            e.printStackTrace();
        }

        ThirdPartyConfig.setupDefaults(thirdPartyClasses.keySet());

        List<String> modNames = new ArrayList<>();
        for (Map.Entry<String, Supplier<? extends IThirdParty>> entry : thirdPartyClasses.entrySet()) {
            String modId = entry.getKey();
            if (ThirdPartyConfig.isEnabled(modId) && ModList.get().isLoaded(modId)) {
                IThirdParty mod = entry.getValue().get();
                thirdPartyMods.add(mod);
                if (mod.modType() != null) {
                    loadedModTypes.computeIfAbsent(mod.modType(), k -> new ArrayList<>()).add(mod);
                }
                // TODO: priority system or selectable in config?  right now, last provider found wins
                switch (mod) {
                    case IDocsProvider docsProvider -> docsProviders.put(modId, docsProvider);
                    case ITemperatureProvider temp -> temperatureProvider = temp;
                    default -> {}
                }
                modNames.add(modId);
            }
        }

        Log.info("Third party integration activated for [{}]", String.join(",", modNames));
    }

    public void preInit(IEventBus modBus) {
        discoverMods();

        GENERIC.preInit(modBus);
        for (IThirdParty thirdParty : thirdPartyMods) {
            try {
                thirdParty.preInit(modBus);
            } catch (Throwable e) {
                logError(e, thirdParty.getClass(), "PreInit");
            }
        }
    }

    public void init() {
        GENERIC.init();
        for (IThirdParty thirdParty : thirdPartyMods) {
            try {
                thirdParty.init();
            } catch (Throwable e) {
                logError(e, thirdParty.getClass(), "Init");
            }
        }
    }

    public void postInit() {
        GENERIC.postInit();
        for (IThirdParty thirdParty : thirdPartyMods) {
            try {
                thirdParty.postInit();
            } catch (Throwable e) {
                logError(e, thirdParty.getClass(), "PostInit");
            }
        }
    }

    public void clientPreInit(IEventBus modBus) {
        GENERIC.clientPreInit(modBus);
        for (IThirdParty thirdParty : thirdPartyMods) {
            try {
                thirdParty.clientPreInit(modBus);
            } catch (Throwable e) {
                logError(e, thirdParty.getClass(), "PreInit");
            }
        }
    }

    public void clientInit() {
        GENERIC.clientInit();
        for (IThirdParty thirdParty : thirdPartyMods) {
            try {
                thirdParty.clientInit();
            } catch (Throwable e) {
                logError(e, thirdParty.getClass(), "Client Init");
            }
        }
    }

    private void logError(Throwable e, Class<?> cls, String when) {
        Log.error("Third party integration error: class: {}, phase: {}", cls.getName(), when);
        e.printStackTrace();
    }

    public boolean isModTypeLoaded(ModType modType) {
        return loadedModTypes.containsKey(modType);
    }

    /**
     * Collection of mod types; categories of mod which can be used to control whether blocks/items etc. should be
     * made visible to players (blocks/items are *always* registered, but might need to be hidden if their functionality
     * doesn't make sense without certain other mods present - e.g. the Drone Interface needs a computer mod loaded)
     */
    public enum ModType {
        COMPUTER,
        DOCUMENTATION,
        TEMPERATURE
    }
}
