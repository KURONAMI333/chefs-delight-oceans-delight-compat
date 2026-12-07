package com.kuronami.chefsdelightoceansdelightcompat;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/**
 * Ocean's Delight offers for Chef's Delight's Chef and Cook villagers.
 *
 * <p>Chef's Delight rolls two offers out of the candidate list of the villager's
 * current level, so this adds exactly one offer per level per profession
 * (ten offers total) and every level keeps the host's own choices in play.
 *
 * <p>Pricing follows the bands measured in ChefsDelight 1.0.6's
 * {@code ModEvents.addCustomTrades}: prepared dishes are sold for 1 to 4
 * emeralds (Chef level 1 to 4) and raw ingredients are bought for one emerald
 * per 3 to 9 items. Chef level 5 buys prepared ingredients for 2 emeralds
 * (kelp roll, salmon roll), so the elder guardian slices are bought there.
 * Max uses, price multiplier and the experience values match the host's offers
 * at the same level.
 */
public final class ChefOceanTrades {

    private static final String OCEANS_DELIGHT = "oceansdelight";
    private static final ResourceLocation CHEF =
            ResourceLocation.fromNamespaceAndPath("chefsdelight", "chef");
    private static final ResourceLocation COOK =
            ResourceLocation.fromNamespaceAndPath("chefsdelight", "cook");
    private static final int MAX_USES = 12;
    private static final float PRICE_MULTIPLIER = 0.05F;

    private ChefOceanTrades() {}

    /** Registered on {@code NeoForge.EVENT_BUS} from the mod constructor. */
    public static void addTrades(VillagerTradesEvent event) {
        VillagerProfession profession = event.getType();
        ResourceLocation professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        int added;
        if (CHEF.equals(professionId)) {
            added = addChefTrades(event.getTrades());
        } else if (COOK.equals(professionId)) {
            added = addCookTrades(event.getTrades());
        } else {
            return;
        }
        ChefsDelightOceansDelightCompat.LOGGER.debug("added {} offers to {}",
                added, BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession));
    }

    /** Chef sells the dishes; at master level it buys prepared elder guardian cuts. */
    private static int addChefTrades(Int2ObjectMap<List<ItemListing>> trades) {
        int added = 0;
        added += add(trades, 1, sell("braised_sea_pickle", 1, 1, 3));
        added += add(trades, 2, sell("squid_rings", 1, 2, 12));
        added += add(trades, 3, sell("bowl_of_guardian_soup", 1, 3, 15));
        added += add(trades, 4, sell("cabbage_wrapped_elder_guardian", 1, 4, 18));
        added += add(trades, 5, buy("elder_guardian_slice", 3, 2, 10));
        return added;
    }

    /** Cook buys the raw catch and sells the cheapest prepared food. */
    private static int addCookTrades(Int2ObjectMap<List<ItemListing>> trades) {
        int added = 0;
        added += add(trades, 1, buy("guardian", 3, 1, 3));
        added += add(trades, 2, buy("tentacles", 6, 1, 10));
        added += add(trades, 3, buy("fugu_slice", 6, 1, 10));
        added += add(trades, 4, sell("honey_fried_kelp", 2, 2, 10));
        added += add(trades, 5, sell("fugu_roll", 1, 2, 10));
        return added;
    }

    private static int add(Int2ObjectMap<List<ItemListing>> trades, int level, @Nullable ItemListing listing) {
        if (listing == null) {
            return 0;
        }
        trades.get(level).add(listing);
        return 1;
    }

    /** The villager sells {@code count} of an Ocean's Delight item for {@code emeralds}. */
    @Nullable
    private static BasicItemListing sell(String path, int count, int emeralds, int xp) {
        Item item = oceansDelightItem(path);
        if (item == null) {
            return null;
        }
        return new BasicItemListing(emeralds, new ItemStack(item, count), MAX_USES, xp, PRICE_MULTIPLIER);
    }

    /** The villager pays {@code emeralds} for {@code count} of an Ocean's Delight item. */
    @Nullable
    private static BasicItemListing buy(String path, int count, int emeralds, int xp) {
        Item item = oceansDelightItem(path);
        if (item == null) {
            return null;
        }
        return new BasicItemListing(new ItemStack(item, count), new ItemStack(Items.EMERALD, emeralds),
                MAX_USES, xp, PRICE_MULTIPLIER);
    }

    /**
     * Resolves an item by its registry id instead of a field on Ocean's Delight's
     * classes, so a renamed class or field cannot take the whole mod down. A
     * missing id drops that one trade and logs it.
     */
    @Nullable
    private static Item oceansDelightItem(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(OCEANS_DELIGHT, path);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == null || item == Items.AIR) {
            ChefsDelightOceansDelightCompat.LOGGER.warn("Ocean's Delight has no item {}; the trade using it is skipped", id);
            return null;
        }
        return item;
    }
}
