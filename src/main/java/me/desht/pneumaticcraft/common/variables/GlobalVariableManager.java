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

package me.desht.pneumaticcraft.common.variables;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.common.util.CodecUtil;
import me.desht.pneumaticcraft.lib.Log;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static me.desht.pneumaticcraft.api.PneumaticRegistry.RL;

/**
 * Manages global variables. These are prefixed with '#' or '%'.
 */
public class GlobalVariableManager extends SavedData {
    public static final int MAX_VARIABLE_LEN = 64;

    private static final int MAX_GLOBAL_POS_SIZE = 100;
    private static final int MAX_GLOBAL_STACK_SIZE = 100;
    private static final int MAX_PLAYER_POS_SIZE = 100;
    private static final int MAX_PLAYER_STACK_SIZE = 100;

    private static final Codec<Map<String, BlockPos>> POS_VARS_CODEC = varListCodec(BlockPos.CODEC.fieldOf("pos"));
    private static final Codec<Map<String, ItemStack>> ITEM_VARS_CODEC = varListCodec(CodecUtil.lenientFieldOf(ItemStack.OPTIONAL_CODEC, "item", ItemStack.EMPTY));

    private static final Codec<GlobalVariableManager> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            CodecUtil.lenientFieldOf(POS_VARS_CODEC, "globalVars", Map.of()).forGetter(gvm -> gvm.globalVars),
            CodecUtil.lenientFieldOf(ITEM_VARS_CODEC, "globalItemVars", Map.of()).forGetter(gvm -> gvm.globalItemVars),
            CodecUtil.lenientFieldOf(playerVarsCodec(POS_VARS_CODEC), "playerVars", ImmutableTable.of()).forGetter(gvm -> gvm.playerVars),
            CodecUtil.lenientFieldOf(playerVarsCodec(ITEM_VARS_CODEC), "playerItemVars", ImmutableTable.of()).forGetter(gvm -> gvm.playerItemVars)
    ).apply(builder, GlobalVariableManager::new));

    private static final SavedDataType<GlobalVariableManager> TYPE = new SavedDataType<>(RL("global_variables"),
            GlobalVariableManager::new, CODEC);
    // where this data was saved before 26.1; saved data now has a namespaced id, so vanilla doesn't look here
    private static final LevelResource LEGACY_FILE = new LevelResource("data/PneumaticCraftGlobalVariables.dat");
    private static final GlobalVariableManager CLIENT_INSTANCE = new GlobalVariableManager();

    private static ServerLevel overworld;

    private final Map<String, BlockPos> globalVars = new HashMap<>();
    private final Map<String, ItemStack> globalItemVars = new HashMap<>();
    private final Table<UUID, String, BlockPos> playerVars = HashBasedTable.create();
    private final Table<UUID, String, ItemStack> playerItemVars = HashBasedTable.create();

    public static GlobalVariableManager getInstance() {
        if (EffectiveSide.get() == LogicalSide.CLIENT) {
            return CLIENT_INSTANCE;
        } else {
            return getOrLoad(getOverworld());
        }
    }

    private GlobalVariableManager() {
    }

    private GlobalVariableManager(Map<String, BlockPos> globalVars, Map<String, ItemStack> globalItemVars,
                                  Table<UUID, String, BlockPos> playerVars, Table<UUID, String, ItemStack> playerItemVars) {
        this.globalVars.putAll(globalVars);
        this.globalItemVars.putAll(globalItemVars);
        this.playerVars.putAll(playerVars);
        this.playerItemVars.putAll(playerItemVars);
    }

    private static GlobalVariableManager getOrLoad(ServerLevel level) {
        SavedDataStorage storage = level.getDataStorage();
        GlobalVariableManager gvm = storage.get(TYPE);
        if (gvm == null) {
            gvm = loadLegacyFile(level.getServer().getWorldPath(LEGACY_FILE), level.registryAccess())
                    .orElseGet(GlobalVariableManager::new);
            storage.set(TYPE, gvm);
        }
        return gvm;
    }

    private static Optional<GlobalVariableManager> loadLegacyFile(Path path, HolderLookup.Provider provider) {
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        try {
            CompoundTag tag = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
            return CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), tag.getCompoundOrEmpty("data"))
                    .resultOrPartial(err -> Log.error("Can't parse global variables from {}: {}", path, err));
        } catch (IOException e) {
            Log.error("Can't read global variables from {}: {}", path, e.getMessage());
            return Optional.empty();
        }
    }

    private static ServerLevel getOverworld() {
        if (overworld == null) {
            overworld = ServerLifecycleHooks.getCurrentServer().getLevel(Level.OVERWORLD);
            if (overworld == null) {
                throw new IllegalStateException("Overworld not initialized!");
            }
        }
        return overworld;
    }

    boolean hasPos(String varName) {
        return globalVars.containsKey(varName);
    }

    boolean hasPos(UUID ownerUUID, String varName) {
        return playerVars.contains(ownerUUID, varName);
    }

    BlockPos getPos(String varName) {
        return globalVars.getOrDefault(varName, BlockPos.ZERO);
    }

    BlockPos getPos(UUID ownerUUID, String varName) {
        BlockPos pos = playerVars.get(ownerUUID, varName);
        return pos == null ? BlockPos.ZERO : pos;
    }

    private <K> boolean mayInsert(Map<K, ?> map, K key, int limit) {
        return map.size() < limit || map.containsKey(key);
    }

    void setPos(String varName, BlockPos pos) {
        if (!varName.isEmpty()) {
            if (pos == null) {
                globalVars.remove(varName);
            } else if (mayInsert(globalVars, varName, MAX_GLOBAL_POS_SIZE)) {
                globalVars.put(varName, pos);
            }
            setDirty();
        }
    }

    void setPos(UUID ownerUUID, String varName, BlockPos coord) {
        if (!varName.isEmpty()) {
            if (coord == null) {
                playerVars.remove(ownerUUID, varName);
            } else if (mayInsert(playerVars.row(ownerUUID), varName, MAX_PLAYER_POS_SIZE)) {
                playerVars.put(ownerUUID, varName, coord);
            }
            setDirty();
        }
    }

    void setStack(String varName, ItemStack item) {
        if (!varName.isEmpty()) {
            if (item.isEmpty()) {
                globalItemVars.remove(varName);
            } else if (mayInsert(globalItemVars, varName, MAX_GLOBAL_STACK_SIZE)) {
                globalItemVars.put(varName, item);
            }
            setDirty();
        }
    }

    void setStack(UUID ownerUUID, String varName, ItemStack item) {
        if (!varName.isEmpty()) {
            if (item.isEmpty()) {
                playerItemVars.remove(ownerUUID, varName);
            } else if (mayInsert(playerItemVars.row(ownerUUID), varName, MAX_PLAYER_STACK_SIZE)) {
                playerItemVars.put(ownerUUID, varName, item);
            }
            setDirty();
        }
    }

    boolean hasStack(String varName) {
        return globalItemVars.containsKey(varName);
    }

    boolean hasStack(UUID ownerUUID, String varName) {
        return playerItemVars.contains(ownerUUID, varName);
    }

    ItemStack getStack(String varName) {
        return globalItemVars.getOrDefault(varName, ItemStack.EMPTY);
    }

    ItemStack getStack(UUID ownerUUID, String varName) {
        ItemStack stack = playerItemVars.get(ownerUUID, varName);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /**
     * A list of {@code {varName, <value>}} compounds, as a map of variable name to value
     */
    private static <V> Codec<Map<String, V>> varListCodec(MapCodec<V> valueField) {
        Codec<Map.Entry<String, V>> entryCodec = RecordCodecBuilder.create(builder -> builder.group(
                CodecUtil.lenientFieldOf(Codec.STRING, "varName", "").forGetter(Map.Entry::getKey),
                valueField.forGetter(Map.Entry::getValue)
        ).apply(builder, Map::entry));
        return CodecUtil.lenientListOf(entryCodec).xmap(
                list -> {
                    Map<String, V> map = new HashMap<>();
                    list.forEach(entry -> map.put(entry.getKey(), entry.getValue()));
                    return map;
                },
                map -> List.copyOf(map.entrySet())
        );
    }

    /**
     * A compound of player UUID (as a string) to that player's variables
     */
    private static <V> Codec<Table<UUID, String, V>> playerVarsCodec(Codec<Map<String, V>> varsCodec) {
        return Codec.unboundedMap(Codec.STRING, varsCodec).xmap(
                map -> {
                    Table<UUID, String, V> table = HashBasedTable.create();
                    map.forEach((id, vars) -> {
                        try {
                            UUID uuid = UUID.fromString(id);
                            vars.forEach((varName, value) -> table.put(uuid, varName, value));
                        } catch (IllegalArgumentException e) {
                            Log.warning("ignoring variables for invalid player UUID '{}'", id);
                        }
                    });
                    return table;
                },
                table -> {
                    Map<String, Map<String, V>> map = new HashMap<>();
                    table.rowMap().forEach((uuid, vars) -> map.put(uuid.toString(), vars));
                    return map;
                }
        );
    }

    public Collection<String> getAllActiveVariableNames(Player player) {
        Set<String> varNames = new HashSet<>();
        varNames.addAll(globalVars.keySet().stream().filter(s -> !s.isEmpty()).map(s -> "%" + s).toList());
        varNames.addAll(globalItemVars.keySet().stream().filter(s -> !s.isEmpty()).map(s -> "%" + s).toList());
        if (player != null) {
            varNames.addAll(playerVars.row(player.getUUID()).keySet().stream().filter(s -> !s.isEmpty()).map(s -> "#" + s).toList());
            varNames.addAll(playerItemVars.row(player.getUUID()).keySet().stream().filter(s -> !s.isEmpty()).map(s -> "#" + s).toList());
        }
        return varNames;
    }

    @EventBusSubscriber(modid = Names.MOD_ID)
    public static class Listener {
        @SubscribeEvent
        public static void onServerStarting(ServerAboutToStartEvent event) {
            // clear reference to the overworld; necessary when using integrated server & changing worlds
            overworld = null;
        }
    }
}
