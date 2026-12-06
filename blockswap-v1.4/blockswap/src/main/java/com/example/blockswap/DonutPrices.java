package com.example.blockswap;

import net.fabricmc.fabric.api.item.v1.ItemTooltipCallback;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;

/** Adds a green "$ price" line under the item name in tooltips (client-side, per single item). */
public final class DonutPrices {
    private DonutPrices() {}

    private static final Map<Item, String> PRICES = new HashMap<>();

    static {
        PRICES.put(Items.DIAMOND_BLOCK, "106K");
        PRICES.put(Items.DEEPSLATE_EMERALD_ORE, "2.1M");
        PRICES.put(Items.GILDED_BLACKSTONE, "7.7M");
        PRICES.put(Items.DRAGON_HEAD, "148M");
        PRICES.put(Items.ELYTRA, "612M");
        PRICES.put(Items.RESPAWN_ANCHOR, "82K");
        PRICES.put(Items.ANCIENT_DEBRIS, "8.2M");
        PRICES.put(Items.NETHERITE_BLOCK, "147M");
        PRICES.put(Items.ENCHANTED_GOLDEN_APPLE, "3.2M");
        PRICES.put(Items.NETHERITE_INGOT, "16.4M");
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            BlockSwapConfig.Settings s = BlockSwapConfig.data.settings;
            if (!s.enabled || !s.donutPrices) return;
            String price = PRICES.get(stack.getItem());   // keyed on the REAL item, never the swapped look
            if (price == null) return;
            Text line = Text.literal("$ ").formatted(Formatting.GREEN, Formatting.BOLD)
                    .append(Text.literal(price).formatted(Formatting.WHITE));
            if (lines.isEmpty()) lines.add(line); else lines.add(1, line);   // right under the name
        });
    }
}
