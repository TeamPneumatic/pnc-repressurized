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

package me.desht.pneumaticcraft.common.amadron;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import me.desht.pneumaticcraft.api.crafting.recipe.AmadronRecipe;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.common.config.ConfigHelper;
import me.desht.pneumaticcraft.common.config.subconfig.AmadronPlayerOffers;
import me.desht.pneumaticcraft.common.entity.drone.AmadroneEntity;
import me.desht.pneumaticcraft.common.inventory.AmadronMenu;
import me.desht.pneumaticcraft.common.item.AmadronTabletItem;
import me.desht.pneumaticcraft.common.network.NetworkHandler;
import me.desht.pneumaticcraft.common.network.PacketSyncAmadronOffers;
import me.desht.pneumaticcraft.common.recipes.amadron.AmadronOffer;
import me.desht.pneumaticcraft.common.recipes.amadron.AmadronPlayerOffer;
import me.desht.pneumaticcraft.common.registry.ModEntityTypes;
import me.desht.pneumaticcraft.common.registry.ModRecipeTypes;
import me.desht.pneumaticcraft.common.util.IOHelper;
import me.desht.pneumaticcraft.lib.Log;
import me.desht.pneumaticcraft.mixin.accessors.ChunkMapAccess;
import me.desht.pneumaticcraft.mixin.accessors.VillagerTradeAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

import static me.desht.pneumaticcraft.common.util.PneumaticCraftUtils.xlate;

public enum AmadronOfferManager {
    INSTANCE;

    // static trades, always available: loaded from recipes datapack
    private final List<AmadronOffer> staticOffers = new ArrayList<>();
    // periodic trades, randomly appear: loaded from recipes datapack
    private final Int2ObjectMap<List<AmadronOffer>> periodicOffers = new Int2ObjectOpenHashMap<>();  // a list due to random access needs
    // maps villager profession/level to list of trades
    private final Map<String,List<AmadronOffer>> villagerTrades = new HashMap<>();
    // villager professions which actually have some trades
    private final List<Holder.Reference<VillagerProfession>> validProfessions = new ArrayList<Holder.Reference<VillagerProfession>>();
    // A complete collection of all known offers
    private final Map<Identifier, AmadronOffer> allOffers = new HashMap<>();
    // And these are the offers which are actually available via the Amadron Tablet (and shown in JEI) at this time
    private final Map<Identifier, AmadronOffer> activeOffers = new LinkedHashMap<>();
    // rebuild offers?  true initially and after a /reload
    private boolean rebuildRequired = true;
    // true if villager trades couldn't be discovered yet because no overworld chunk was loaded
    private boolean villagerDiscoveryPending = false;

    public static AmadronOfferManager getInstance() {
        return INSTANCE;
    }

    public AmadronOffer getOffer(Identifier offerId) {
        return allOffers.get(offerId);
    }

    public Collection<AmadronOffer> getActiveOffers() {
        return activeOffers.values();
    }

    /**
     * Try to add a player->player offer.
     *
     * @param offer the offer to add
     * @return true if the offer was added, false if an equivalent offer already exists or the offer is invalid
     */
    public boolean addPlayerOffer(AmadronPlayerOffer offer) {
        if (hasSimilarPlayerOffer(offer)) return false;
        if (offer.getInput().isEmpty() || offer.getOutput().isEmpty()) return false;
        if (getPlayerOffers(offer.getPlayerId()).count() >= ConfigHelper.common().amadron.maxTradesPerPlayer.get()) return false;

        getPlayerOffers().put(offer.getOfferId(), offer);
        addOffer(activeOffers, offer);
        addOffer(allOffers, offer);
        addOffer(allOffers, offer.getReversedOffer());
        NetworkHandler.sendNonLocal(PacketSyncAmadronOffers.create(true));
        saveAll();
        return true;
    }

    public boolean removePlayerOffer(AmadronPlayerOffer offer) {
        if (getPlayerOffers().remove(offer.getOfferId()) != null) {
            activeOffers.remove(offer.getOfferId());
            allOffers.remove(offer.getOfferId());
            allOffers.remove(AmadronPlayerOffer.getReversedId(offer.getOfferId()));
            NetworkHandler.sendNonLocal(PacketSyncAmadronOffers.create(true));
            saveAll();
            return true;
        } else {
            return false;
        }
    }

    public boolean hasSimilarPlayerOffer(AmadronPlayerOffer offer) {
        return getPlayerOffers().values().stream().anyMatch(existing -> existing.equivalentTo(offer));
    }

    private Map<Identifier, AmadronPlayerOffer> getPlayerOffers() {
        return AmadronPlayerOffers.INSTANCE.getPlayerOffers();
    }

    private Stream<AmadronPlayerOffer> getPlayerOffers(UUID playerId) {
        return getPlayerOffers().values().stream().filter(o -> o.getPlayerId().equals(playerId));
    }

    /**
     * Called client-side (from PacketSyncAmadronOffers) to sync up the active offer list.
     * @param newOffers the new offers
     * @param notifyPlayer true to notify players of new offers
     */
    public void syncOffers(Collection<AmadronOffer> newOffers, boolean notifyPlayer) {
        activeOffers.clear();
        newOffers.forEach(offer -> addOffer(activeOffers, offer));

        Log.debug("Received {} active Amadron offers from server", activeOffers.size() );
        if (notifyPlayer && ConfigHelper.client().general.notifyAmadronOfferUpdates.get()) {
            maybeNotifyPlayerOfUpdates(ClientUtils.getClientPlayer());
        }
    }

    private void maybeNotifyPlayerOfUpdates(Player player) {
        PlayerInventoryWrapper wrapper = PlayerInventoryWrapper.of(player);
        ResourceHandler<ItemResource> inv = new CombinedResourceHandler<>(wrapper.getMainSlots(), wrapper.getHandSlot(InteractionHand.OFF_HAND));
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getResource(i).getItem() instanceof AmadronTabletItem) {
                player.sendSystemMessage(xlate("pneumaticcraft.message.amadron.offersUpdated"));
                break;
            }
        }
    }

    void maybeNotifyLocalPlayerOfUpdates() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && !server.isDedicatedServer()) {
            for (Player player : server.getPlayerList().getPlayers()) {
                if (server.isSingleplayerOwner(player.nameAndId())) {
                    maybeNotifyPlayerOfUpdates(player);
                    break;
                }
            }
        }
    }

    /**
     * Called client-side (from PacketAmadronUpdateStock) to update stock levels of an offer that someone just purchased.
     * @param id offer ID, must be in the active offers list
     * @param stock new stock level
     */
    public void updateStock(Identifier id, int stock) {
        AmadronRecipe offer = activeOffers.get(id);
        if (offer != null) {
            offer.setStock(stock);
        } else {
            Log.warning("Received stock update for offer id {} ({}) but it's not in the active list!");
        }
    }

    public int countPlayerOffers(UUID playerId) {
        return (int) activeOffers.values().stream()
                .filter(offer -> offer instanceof AmadronPlayerOffer po && po.getPlayerId().equals(playerId))
                .count();
    }

    /**
     * Called every 30 seconds: Amadron will send drones to restock custom player offers, and also to pay out
     * any pending payments for custom offers.
     */
    public void tryRestockPlayerOffers() {
        boolean needSave = false;
        for (AmadronPlayerOffer offer : getPlayerOffers().values()) {
            AmadronPlayerOffer reversed = offer.getReversedOffer();
            BlockEntity provider = offer.getProvidingTileEntity();
            int possiblePickups = offer.getOutput().apply(
                    itemStack -> IOHelper.getInventoryForBlock(provider).map(h -> offer.getOutput().countTradesInInventory(h)).orElse(0),
                    fluidStack -> IOHelper.getFluidHandlerForBlock(provider).map(h -> offer.getOutput().countTradesInTank(h)).orElse(0)
            );
            if (possiblePickups > 0) {
                AmadroneEntity drone = AmadronMenu.retrieveOrder(null, offer.getReversedOffer(), possiblePickups,
                        offer.getProvidingPos(), offer.getProvidingPos());
                if (drone != null) {
                    drone.setHandlingOffer(reversed.getOfferId(), possiblePickups, ItemStack.EMPTY,
                            "Restock", AmadroneEntity.AmadronAction.RESTOCKING);
                }
            }
            if (offer.payout()) needSave = true;
        }
        if (needSave) saveAll();
    }

    /**
     * Called when the server is stopping to ensure everything is serialized
     */
    public void saveAll() {
        AmadronPlayerOffers.save();
    }

    private <T extends AmadronOffer> void addOffer(Map<Identifier, T> map, T offer) {
        map.put(offer.getOfferId(), offer);
    }

    /**
     * Called on a resource reload (including startup) and periodically to shuffle new periodic offers in
     */
    public void compileActiveOffersList() {
        activeOffers.clear();
        allOffers.clear();

        // static offers first
        staticOffers.forEach(offer -> {
            addOffer(activeOffers, offer);
            addOffer(allOffers, offer);
        });

        Random rand = ThreadLocalRandom.current();

        // random periodic trades
        int s1 = allOffers.size();
        periodicOffers.values().forEach(offers -> offers.forEach(offer -> addOffer(allOffers, offer)));
        int nPeriodics = allOffers.size() - s1;
        for (int i = 0; i < Math.min(nPeriodics, ConfigHelper.common().amadron.numPeriodicOffers.get()); i++) {
            AmadronOffer offer = pickRandomPeriodicTrade(rand);
            if (offer != null) addOffer(activeOffers, offer);
        }

        // random villager trades
        int s2 = allOffers.size();
        villagerTrades.values().forEach(offers -> offers.forEach(offer -> addOffer(allOffers, offer)));
        int nVillager = allOffers.size() - s2;
        if (!validProfessions.isEmpty()) {
            for (int i = 0; i < Math.min(nVillager, ConfigHelper.common().amadron.numVillagerOffers.get()); i++) {
                pickRandomVillagerTrade(validProfessions.get(rand.nextInt(validProfessions.size())), rand)
                        .ifPresent(offer -> addOffer(activeOffers, offer));
            }
        }

        // finally, player->player trades
        addPlayerOffers();

        // reset offer stock levels to initial
        for (AmadronRecipe r : activeOffers.values()) {
            if (r.getMaxStock() > 0) r.setStock(r.getMaxStock());
        }

        // send active list to all clients (but not the local player for an integrated server)
        NetworkHandler.sendNonLocal(PacketSyncAmadronOffers.create(true));
        maybeNotifyLocalPlayerOfUpdates();
        Log.debug("{} active Amadron offers to sync to clients", activeOffers.size());
    }

    public void addPlayerOffers() {
        getPlayerOffers().forEach((id, playerOffer) -> {
            addOffer(activeOffers, playerOffer);
            addOffer(allOffers, playerOffer);
            addOffer(allOffers, playerOffer.getReversedOffer());
        });
    }

    private AmadronOffer pickRandomPeriodicTrade(Random rand) {
        int level = getWeightedTradeLevel(rand);
        do {
            List<AmadronOffer> offers = periodicOffers.get(level);
            if (offers != null && !offers.isEmpty()) {
                int idx = rand.nextInt(offers.size());
                return offers.get(idx);
            } else {
                level--;
            }
        } while (level > 0);
        Log.debug("Amadron: no periodic offers of level {} or lower", level);
        return null;
    }

    private Optional<AmadronOffer> pickRandomVillagerTrade(Holder.Reference<VillagerProfession> profession, Random rand) {
        int level = getWeightedTradeLevel(rand);
        do {
            String key = profession.getRegisteredName() + "_" + level;
            List<AmadronOffer> offers = villagerTrades.get(key);
            if (offers != null && !offers.isEmpty()) {
                int idx = rand.nextInt(offers.size());
                return Optional.ofNullable(offers.get(idx));
            } else {
                level--;
            }
        } while (level > 0);
        return Optional.empty();
    }

    private int getWeightedTradeLevel(Random rand) {
        // weighted trade level makes higher level trades much rarer
        int n = rand.nextInt(100);
        if (n < 50) {
            return 1;
        } else if (n < 75) {
            return 2;
        } else if (n < 90) {
            return 3;
        } else if (n < 97) {
            return 4;
        } else {
            return 5;
        }
    }

    /**
     * Discover all the possible villager trades. This needs a loaded overworld chunk, which isn't always available: a
     * dedicated server has no loaded chunks until a player joins.
     *
     * @return true if discovery is complete, false if it needs to be tried again later
     */
    private boolean discoverVillagerTrades(ServerLevel serverLevel) {
        if (!villagerTrades.isEmpty()) return true;

        BlockPos loadedPos = findLoadedPos(serverLevel);
        if (loadedPos == null) {
            return false;
        }

        Set<Holder.Reference<VillagerProfession>> validSet = new HashSet<>();
        var professions = serverLevel.registryAccess().lookupOrThrow(Registries.VILLAGER_PROFESSION);
        var sets = serverLevel.registryAccess().lookupOrThrow(Registries.TRADE_SET);

        professions.listElements().forEach(profession ->
                profession.value().tradeSetsByLevel().forEach((tradeLevel, tradeSetKey) -> {
                    TradeSet tradeSet = sets.getOrThrow(tradeSetKey).value();
                    LootContext lootContext = makeDummyLootContext(serverLevel, loadedPos, tradeSet);
                    int idx = 1;
                    for (var tradeHolder : tradeSet.getTrades()) {
                        VillagerTrade trade = tradeHolder.value();
                        if (shouldSkipTrade(trade)) continue;
                        MerchantOffer offer = trade.getOffer(lootContext);
                        if (offer != null && !offer.getBaseCostA().isEmpty() && !offer.getResult().isEmpty()) {
                            String key = profession.getRegisteredName() + "_" + tradeLevel;
                            Identifier offerId = Identifier.parse(key + "_" + idx++);
                            villagerTrades.computeIfAbsent(key, _ -> new ArrayList<>())
                                    .add(AmadronOffer.villagerTrade(offerId, offer, tradeLevel));
                            validSet.add(profession);
                        }
                    }
                }));

        validProfessions.addAll(validSet);

        return true;
    }

    private boolean shouldSkipTrade(VillagerTrade trade) {
        return ((VillagerTradeAccess) trade).getGivenItemModifiers().stream()
                .anyMatch(m -> m instanceof ExplorationMapFunction);
    }

    @Nullable
    private BlockPos findLoadedPos(ServerLevel serverLevel) {
        // find an already-loaded chunk so that we know we definitely aren't forcing any chunk loading
        // note: serverLevel is the overworld
        var updating = ((ChunkMapAccess) serverLevel.getChunkSource().chunkMap).getUpdatingChunkMap();
        return updating.values().stream()
                .filter(c -> c.getFullStatus() == FullChunkStatus.FULL)
                .findFirst()
                .map(c -> c.getPos().getMiddleBlockPosition(64))
                .orElse(null);
    }

    private LootContext makeDummyLootContext(ServerLevel serverLevel, BlockPos pos, TradeSet tradeSet) {
        var dummy = new AmadroneEntity(ModEntityTypes.AMADRONE.get(), serverLevel);
        dummy.setPos(Vec3.atCenterOf(pos));

        return new LootContext.Builder(
                new LootParams.Builder(serverLevel)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                        .withParameter(LootContextParams.THIS_ENTITY, dummy)
                        .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                        .create(LootContextParamSets.VILLAGER_TRADE)
        ).create(tradeSet.randomSequence());
    }

    public void rebuildRequired() {
        rebuildRequired = true;
    }

    public void checkForFullRebuild(ServerLevel level) {
        if (rebuildRequired) {
            Log.debug("Rebuilding Amadron offer list");

            staticOffers.clear();
            periodicOffers.clear();

            ModRecipeTypes.AMADRON.get().allRecipeHolders(level).forEach(recipe -> {
                if (recipe.value() instanceof AmadronOffer offer) {
                    if (offer.isStaticOffer()) {
                        staticOffers.add(offer);
                    } else {
                        periodicOffers.computeIfAbsent(offer.getTradeLevel(), l -> new ArrayList<>()).add(offer);
                    }
                }
            });

            villagerDiscoveryPending = !discoverVillagerTrades(level);
            compileActiveOffersList();

            rebuildRequired = false;
        } else if (villagerDiscoveryPending && discoverVillagerTrades(level)) {
            Log.debug("Discovered villager trades, updating Amadron offer list");

            villagerDiscoveryPending = false;
            compileActiveOffersList();
        }
    }

    public boolean isActive(Identifier offerId) {
        return activeOffers.containsKey(offerId);
    }

    public void clearVillagerTrades() {
        // clear discovered villager trades on reload since trades are now data-driven
        villagerTrades.clear();
        validProfessions.clear();
    }

    @EventBusSubscriber(modid = Names.MOD_ID, value = Dist.CLIENT)
    public static class EventListener {
        @SubscribeEvent
        public static void onRecipesAvailable(RecipesReceivedEvent event) {
            NetworkHandler.sendToServer(PacketSyncAmadronOffers.createRequest());
        }
    }
}
