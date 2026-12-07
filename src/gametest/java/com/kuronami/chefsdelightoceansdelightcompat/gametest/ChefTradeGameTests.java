package com.kuronami.chefsdelightoceansdelightcompat.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.chefsdelightoceansdelightcompat.ChefsDelightOceansDelightCompat;
import com.scouter.oceansdelight.items.ODItems;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.redstonegames.chefsdelight.villager.ModVillagers;

/**
 * Checks that the offers are injected through the real event bus.
 *
 * <p>Each test builds an empty level 1-5 trade table, posts a
 * {@link VillagerTradesEvent} for the host's profession and then looks for the
 * offer this mod is expected to have appended. Posting (instead of calling the
 * listener directly) also proves the game-bus registration made in the mod
 * constructor.
 */
@GameTestHolder(ChefsDelightOceansDelightCompat.MODID)
public final class ChefTradeGameTests {

    private static final int MAX_USES = 12;

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chefOffers(GameTestHelper helper) {
        Int2ObjectMap<List<ItemListing>> trades = emptyTradeTable();
        NeoForge.EVENT_BUS.post(new VillagerTradesEvent(trades, ModVillagers.CHEF.value()));

        assertOffer(helper, trades.get(1), Items.EMERALD, 1, ODItems.BRAISED_SEA_PICKLE.get(), 1, 3);
        assertOffer(helper, trades.get(2), Items.EMERALD, 2, ODItems.SQUID_RINGS.get(), 1, 12);
        assertOffer(helper, trades.get(3), Items.EMERALD, 3, ODItems.BOWL_OF_GUARDIAN_SOUP.get(), 1, 15);
        assertOffer(helper, trades.get(4), Items.EMERALD, 4, ODItems.CABBAGE_WRAPPED_ELDER_GUARDIAN.get(), 1, 18);
        // Chef level 5 pays emeralds for prepared cuts instead of selling a dish.
        assertOffer(helper, trades.get(5), ODItems.ELDER_GUARDIAN_SLICE.get(), 3, Items.EMERALD, 2, 10);
        assertOnePerLevel(helper, trades);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cookOffers(GameTestHelper helper) {
        Int2ObjectMap<List<ItemListing>> trades = emptyTradeTable();
        NeoForge.EVENT_BUS.post(new VillagerTradesEvent(trades, ModVillagers.COOK.value()));

        // Cook buys the raw catch for emeralds at levels 1-3.
        assertOffer(helper, trades.get(1), ODItems.GUARDIAN.get(), 3, Items.EMERALD, 1, 3);
        assertOffer(helper, trades.get(2), ODItems.TENTACLES.get(), 6, Items.EMERALD, 1, 10);
        assertOffer(helper, trades.get(3), ODItems.FUGU_SLICE.get(), 6, Items.EMERALD, 1, 10);
        assertOffer(helper, trades.get(4), Items.EMERALD, 2, ODItems.HONEY_FRIED_KELP.get(), 2, 10);
        assertOffer(helper, trades.get(5), Items.EMERALD, 2, ODItems.FUGU_ROLL.get(), 1, 10);
        assertOnePerLevel(helper, trades);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otherProfessionsUntouched(GameTestHelper helper) {
        Int2ObjectMap<List<ItemListing>> trades = emptyTradeTable();
        NeoForge.EVENT_BUS.post(new VillagerTradesEvent(trades, net.minecraft.world.entity.npc.VillagerProfession.FARMER));
        for (int level = 1; level <= 5; level++) {
            int ours = countOceansOffers(trades.get(level));
            helper.assertTrue(ours == 0, "farmer level " + level + " got " + ours + " Ocean's Delight offers");
        }
        helper.succeed();
    }

    /** The event reaches every listener (the host and Farmer's Delight add their own), so count only this mod's offers. */
    private static void assertOnePerLevel(GameTestHelper helper, Int2ObjectMap<List<ItemListing>> trades) {
        for (int level = 1; level <= 5; level++) {
            int ours = countOceansOffers(trades.get(level));
            helper.assertTrue(ours == 1, "level " + level + " has " + ours + " Ocean's Delight offers, expected 1");
        }
    }

    private static int countOceansOffers(List<ItemListing> listings) {
        RandomSource random = RandomSource.create(0L);
        int count = 0;
        for (ItemListing listing : listings) {
            MerchantOffer offer;
            try {
                offer = listing.getOffer(null, random);
            } catch (RuntimeException e) {
                continue; // other mods' listings may need a real trader
            }
            if (offer == null) {
                continue;
            }
            if (isOceans(offer.getBaseCostA()) || isOceans(offer.getResult())) {
                count++;
            }
        }
        return count;
    }

    private static boolean isOceans(ItemStack stack) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("oceansdelight");
    }

    private static Int2ObjectMap<List<ItemListing>> emptyTradeTable() {
        Int2ObjectMap<List<ItemListing>> trades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= 5; level++) {
            trades.put(level, new ArrayList<>());
        }
        return trades;
    }

    /**
     * Looks for one offer built from {@code costItem x costCount} into
     * {@code resultItem x resultCount} and checks the max uses and experience.
     * The host's own offers sit in the same list, so this searches by content
     * rather than by index.
     */
    private static void assertOffer(GameTestHelper helper, List<ItemListing> listings,
            Item costItem, int costCount, Item resultItem, int resultCount, int xp) {
        RandomSource random = RandomSource.create(0L);
        for (ItemListing listing : listings) {
            MerchantOffer offer = listing.getOffer(null, random);
            if (offer == null) {
                continue;
            }
            ItemStack cost = offer.getBaseCostA();
            ItemStack result = offer.getResult();
            if (!cost.is(costItem) || cost.getCount() != costCount
                    || !result.is(resultItem) || result.getCount() != resultCount) {
                continue;
            }
            if (offer.getMaxUses() != MAX_USES) {
                helper.fail("max uses is " + offer.getMaxUses() + " for " + describe(costItem, costCount));
            }
            if (offer.getXp() != xp) {
                helper.fail("xp is " + offer.getXp() + ", expected " + xp + " for " + describe(costItem, costCount));
            }
            if (offer.getPriceMultiplier() != 0.05F) {
                helper.fail("price multiplier is " + offer.getPriceMultiplier() + ", expected 0.05 for " + describe(costItem, costCount));
            }
            return;
        }
        helper.fail("no offer " + describe(costItem, costCount) + " -> " + resultCount + "x "
                + nameOf(resultItem) + " among " + listings.size() + " candidates");
    }

    private static String describe(Item item, int count) {
        return count + "x " + nameOf(item);
    }

    private static String nameOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
