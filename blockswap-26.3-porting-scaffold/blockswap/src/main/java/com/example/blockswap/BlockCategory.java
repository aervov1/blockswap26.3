package com.example.blockswap;

import java.util.Set;

/** Tabs in the block picker. Categories are guessed from block ids (no registry tags needed). */
public enum BlockCategory {
    ALL("All"), FAVOURITES("Favourites"), NATURAL("Natural"), WOOD("Wood"), STONE("Stone"),
    ORES("Ores"), PLANTS("Plants"), COLORED("Colours"), REDSTONE("Redstone"),
    NETHER_END("Nether/End"), OTHER("Other");

    public final String label;
    BlockCategory(String label) { this.label = label; }

    private static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
            "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    private static final String[] COLOR_SUFFIX = {"wool", "concrete_powder", "concrete", "glazed_terracotta",
            "terracotta", "stained_glass_pane", "stained_glass", "carpet", "banner", "bed", "shulker_box", "candle"};
    private static final Set<String> METAL_BLOCKS = Set.of("coal_block", "iron_block", "gold_block", "diamond_block",
            "emerald_block", "lapis_block", "netherite_block", "raw_iron_block", "raw_gold_block", "raw_copper_block");
    private static final String[] KW_REDSTONE = {"button", "pressure_plate", "redstone", "rail", "piston", "repeater",
            "comparator", "observer", "dropper", "dispenser", "hopper", "lever", "tripwire", "target",
            "daylight_detector", "note_block", "tnt", "slime_block", "honey_block", "lightning_rod", "sculk_sensor",
            "crafter"};
    private static final String[] KW_PLANTS = {"leaves", "sapling", "flower", "tulip", "dandelion", "poppy", "orchid",
            "allium", "azure", "bluet", "daisy", "cornflower", "lily", "rose_bush", "peony", "lilac", "sunflower",
            "fern", "grass", "bush", "vine", "moss", "mushroom", "fungus", "roots", "azalea", "kelp", "coral",
            "sprouts", "cactus", "sugar_cane", "pumpkin", "melon", "dripleaf", "propagule", "pitcher", "torchflower",
            "spore_blossom", "cocoa", "sweet_berry", "lichen"};
    private static final String[] KW_NETHER_END = {"nether", "soul_", "basalt", "blackstone", "glowstone", "magma",
            "shroomlight", "nylium", "wart", "quartz", "obsidian", "end_", "purpur", "chorus", "dragon"};
    private static final String[] WOOD_TYPES = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
            "cherry", "pale_oak", "bamboo", "crimson", "warped"};
    private static final String[] KW_STONE = {"stone", "cobble", "deepslate", "brick", "andesite", "diorite", "granite",
            "tuff", "calcite", "prismarine", "glass", "smooth_", "polished_", "chiseled_", "cut_", "dripstone"};
    private static final String[] KW_NATURAL = {"dirt", "grass_block", "sand", "gravel", "clay", "snow", "ice", "mud",
            "podzol", "mycelium", "farmland", "sponge", "sculk", "bedrock", "amethyst", "budding", "egg", "frogspawn",
            "cobweb", "honeycomb", "bone_block", "mushroom"};

    private static boolean any(String p, String[] keys) {
        for (String k : keys) if (p.contains(k)) return true;
        return false;
    }

    /** Which tab a block (by registry path, e.g. "birch_log") belongs to. First match wins. */
    public static BlockCategory classify(String p) {
        for (String c : COLORS) for (String s : COLOR_SUFFIX) if (p.equals(c + "_" + s)) return COLORED;
        if (p.equals("terracotta") || p.equals("shulker_box") || p.equals("candle")) return COLORED;

        if (p.endsWith("_ore") || p.equals("ancient_debris") || p.startsWith("raw_") || METAL_BLOCKS.contains(p)
                || p.contains("copper")) return ORES;
        if (any(p, KW_REDSTONE)) return REDSTONE;

        boolean mushroomBlock = p.contains("mushroom_block") || p.equals("mushroom_stem");
        if (!mushroomBlock && !p.equals("grass_block") && (any(p, KW_PLANTS) || p.equals("bamboo"))) return PLANTS;

        if (any(p, KW_NETHER_END)) return NETHER_END;

        boolean wood = p.contains("planks") || p.contains("_log") || p.contains("_wood") || p.startsWith("stripped_")
                || p.contains("_stem") || p.contains("hyphae");
        for (String t : WOOD_TYPES) if (p.startsWith(t + "_")) wood = true;
        if (wood) return WOOD;

        if (any(p, KW_STONE)) return STONE;
        if (any(p, KW_NATURAL)) return NATURAL;
        return OTHER;
    }
}
