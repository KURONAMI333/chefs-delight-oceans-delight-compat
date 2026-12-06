package com.kuronami.chefsdelightoceansdelightcompat;

import java.util.List;

import com.scouter.oceansdelight.items.ODItems;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.redstonegames.chefsdelight.villager.ModVillagers;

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

    private static final int MAX_USES = 12;
    private static final float PRICE_MULTIPLIER = 0.05F;

    private ChefOceanTrades() {}

    /** Registered on {@code NeoForge.EVENT_BUS} from the mod constructor. */
    public static void addTrades(VillagerTradesEvent event) {
        VillagerProfession profession = event.getType();
        int added;
        if (profession == ModVillagers.CHEF.value()) {
            added = addChefTrades(event.getTrades());
        } else if (profession == ModVillagers.COOK.value()) {
            added = addCookTrades(event.getTrades());
        } else {
            return;
        }
        ChefsDelightOceansDelightCompat.LOGGER.debug("added {} offers to {}",
                added, BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession));
    }

    /** Chef sells the dishes; at master level it buys prepared elder guardian cuts. */
    private static int addChefTrades(Int2ObjectMap<List<ItemListing>> trades) {
        trades.get(1).add(sell(ODItems.BRAISED_SEA_PICKLE.get(), 1, 1, 3));
        trades.get(2).add(sell(ODItems.SQUID_RINGS.get(), 1, 2, 12));
        trades.get(3).add(sell(ODItems.BOWL_OF_GUARDIAN_SOUP.get(), 1, 3, 15));
        trades.get(4).add(sell(ODItems.CABBAGE_WRAPPED_ELDER_GUARDIAN.get(), 1, 4, 18));
        trades.get(5).add(buy(ODItems.ELDER_GUARDIAN_SLICE.get(), 3, 2, 10));
        return 5;
    }

    /** Cook buys the raw catch and sells the cheapest prepared food. */
    private static int addCookTrades(Int2ObjectMap<List<ItemListing>> trades) {
        trades.get(1).add(buy(ODItems.GUARDIAN.get(), 3, 1, 3));
        trades.get(2).add(buy(ODItems.TENTACLES.get(), 6, 1, 10));
        trades.get(3).add(buy(ODItems.FUGU_SLICE.get(), 6, 1, 10));
        trades.get(4).add(sell(ODItems.HONEY_FRIED_KELP.get(), 2, 2, 10));
        trades.get(5).add(sell(ODItems.FUGU_ROLL.get(), 1, 2, 10));
        return 5;
    }

    /** The villager sells {@code count} of {@code item} for {@code emeralds}. */
    private static BasicItemListing sell(Item item, int count, int emeralds, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, count), MAX_USES, xp, PRICE_MULTIPLIER);
    }

    /** The villager pays {@code emeralds} for {@code count} of {@code item}. */
    private static BasicItemListing buy(Item item, int count, int emeralds, int xp) {
        return new BasicItemListing(new ItemStack(item, count), new ItemStack(Items.EMERALD, emeralds),
                MAX_USES, xp, PRICE_MULTIPLIER);
    }
}
