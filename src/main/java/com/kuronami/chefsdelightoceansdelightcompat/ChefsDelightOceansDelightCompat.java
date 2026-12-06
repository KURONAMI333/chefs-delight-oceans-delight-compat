package com.kuronami.chefsdelightoceansdelightcompat;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

import org.slf4j.Logger;

/**
 * Chef's Delight &amp; Ocean's Delight Compat
 *
 * <p>A small code mod: it listens to {@code VillagerTradesEvent} and adds one
 * Ocean's Delight offer to every level of Chef's Delight's two professions.
 * The offers themselves live in {@link ChefOceanTrades}; no data, blocks, items
 * or lang keys are added.
 */
@Mod(ChefsDelightOceansDelightCompat.MODID)
public final class ChefsDelightOceansDelightCompat {

    public static final String MODID = "chefsdelight_oceansdelight_compat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ChefsDelightOceansDelightCompat(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(ChefOceanTrades::addTrades);
        LOGGER.info("Chef's Delight & Ocean's Delight Compat loaded: Ocean's Delight offers added to Chef and Cook");
    }
}
