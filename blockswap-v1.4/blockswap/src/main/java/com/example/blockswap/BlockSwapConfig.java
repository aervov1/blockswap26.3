package com.example.blockswap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class BlockSwapConfig {
    // ---------- data model (saved as JSON) ----------
    public static class Entry {
        public String real = "minecraft:stone";
        public String fake = "minecraft:diamond_block";
        public boolean enabled = true;
    }

    public static class Profile {
        public String name = "Default";
        public List<Entry> entries = new ArrayList<>();
    }

    public static class Settings {
        public boolean enabled = true;           // master on/off switch
        public boolean swapWorldBlocks = true;
        public boolean showFakeTextureInInventory = true;
        public boolean showFakeNameInInventory = true;
        public boolean swapSounds = true;
        public boolean swapParticles = true;
        public boolean donutPrices = true;
        public int accentColor = 0xE8508F;
        public int panelColor = 0x140F1C;
        public int dimAlpha = 176;
    }

    public static class Data {
        public String activeProfile = "Default";
        public List<Profile> profiles = new ArrayList<>();
        public Settings settings = new Settings();
        public List<String> favourites = new ArrayList<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blockswap.json");

    public static Data data = new Data();

    // ---------- fast lookups used by the mixins ----------
    private static final Map<Block, Block> LOOKUP = new HashMap<>();        // world rendering
    private static final Map<Item, Block> NAME_LOOKUP = new HashMap<>();    // inventory names
    private static final Map<Block, Block> SOUND_LOOKUP = new HashMap<>();   // step/break/place sounds
    private static final Map<Block, Block> PARTICLE_LOOKUP = new HashMap<>(); // walk/break particles

    /** Re-entrancy guard so swapped lookups can't recurse (e.g. stone->dirt and dirt->stone). */
    public static boolean busy = false;

    public static boolean onClientThread() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc != null && mc.isOnThread();
    }

    public static Block soundReplacementFor(Block b) {
        return SOUND_LOOKUP.isEmpty() ? null : SOUND_LOOKUP.get(b);
    }

    public static Block particleReplacementFor(Block b) {
        return PARTICLE_LOOKUP.isEmpty() ? null : PARTICLE_LOOKUP.get(b);
    }
    private static final Map<Item, ItemStack> FAKE_STACKS = new HashMap<>(); // inventory textures

    public static Block replacementFor(Block b) {
        return LOOKUP.isEmpty() ? null : LOOKUP.get(b);
    }

    /** Fake block whose NAME should be shown for this item, or null. */
    public static Block fakeBlockForItem(Item item) {
        return NAME_LOOKUP.isEmpty() ? null : NAME_LOOKUP.get(item);
    }

    /** Stack to draw in place of this one (fake block's item), or the stack itself. */
    public static ItemStack fakeStackFor(ItemStack stack) {
        if (FAKE_STACKS.isEmpty() || stack.isEmpty()) return stack;
        ItemStack fake = FAKE_STACKS.get(stack.getItem());
        return fake != null ? fake : stack;
    }

    public static Block resolve(String id) {
        Identifier ident = Identifier.tryParse(id);
        if (ident == null || !Registries.BLOCK.containsId(ident)) return null;
        return Registries.BLOCK.get(ident);
    }

    public static String idOf(Block b) {
        return Registries.BLOCK.getId(b).toString();
    }

    public static void rebuild() {
        LOOKUP.clear();
        SOUND_LOOKUP.clear();
        PARTICLE_LOOKUP.clear();
        NAME_LOOKUP.clear();
        FAKE_STACKS.clear();
        Settings s = data.settings;
        if (!s.enabled) return;   // master switch off: everything looks vanilla
        for (Entry e : activeProfile().entries) {
            if (!e.enabled) continue;
            Block real = resolve(e.real), fake = resolve(e.fake);
            if (real == null || fake == null || real == fake) continue;
            if (s.swapWorldBlocks) LOOKUP.put(real, fake);
            if (s.swapSounds) SOUND_LOOKUP.put(real, fake);
            if (s.swapParticles) PARTICLE_LOOKUP.put(real, fake);
            Item realItem = real.asItem(), fakeItem = fake.asItem();
            if (realItem != Items.AIR) {
                if (s.showFakeNameInInventory) NAME_LOOKUP.put(realItem, fake);
                if (s.showFakeTextureInInventory && fakeItem != Items.AIR) {
                    FAKE_STACKS.put(realItem, new ItemStack(fakeItem));
                }
            }
        }
    }

    // ---------- profiles ----------
    public static Profile activeProfile() {
        for (Profile p : data.profiles) if (p.name.equals(data.activeProfile)) return p;
        return data.profiles.get(0);
    }

    public static String uniqueProfileName(String base, Profile ignore) {
        String name = base;
        int n = 2;
        while (true) {
            boolean taken = false;
            for (Profile p : data.profiles) if (p != ignore && p.name.equalsIgnoreCase(name)) taken = true;
            if (!taken) return name;
            name = base + " " + n++;
        }
    }

    public static void newProfile(String name) {
        Profile p = new Profile();
        p.name = uniqueProfileName(name, null);
        data.profiles.add(p);
        data.activeProfile = p.name;
        save();
    }

    public static void renameActiveProfile(String name) {
        Profile p = activeProfile();
        p.name = uniqueProfileName(name, p);
        data.activeProfile = p.name;
        save();
    }

    public static void deleteActiveProfile() {
        if (data.profiles.size() <= 1) return;
        data.profiles.remove(activeProfile());
        data.activeProfile = data.profiles.get(0).name;
        save();
    }

    public static void cycleProfile(int dir) {
        int i = data.profiles.indexOf(activeProfile());
        int n = data.profiles.size();
        data.activeProfile = data.profiles.get(((i + dir) % n + n) % n).name;
        save();
    }

    // ---------- favourites ----------
    public static boolean isFavourite(Block b) {
        return data.favourites.contains(idOf(b));
    }

    public static void toggleFavourite(Block b) {
        String id = idOf(b);
        if (!data.favourites.remove(id)) data.favourites.add(id);
        save();
    }

    // ---------- load / save ----------
    private static void ensureValid() {
        if (data.settings == null) data.settings = new Settings();
        if (data.favourites == null) data.favourites = new ArrayList<>();
        if (data.profiles == null) data.profiles = new ArrayList<>();
        if (data.profiles.isEmpty()) data.profiles.add(new Profile());
        for (Profile p : data.profiles) {
            if (p.name == null || p.name.isEmpty()) p.name = "Default";
            if (p.entries == null) p.entries = new ArrayList<>();
        }
        boolean found = false;
        for (Profile p : data.profiles) if (p.name.equals(data.activeProfile)) found = true;
        if (!found) data.activeProfile = data.profiles.get(0).name;
    }

    public static void load() {
        data = new Data();
        try {
            if (Files.exists(FILE)) {
                JsonElement root = JsonParser.parseString(Files.readString(FILE));
                if (root.isJsonArray()) {
                    // old format (v1.0): just a list of swaps -> becomes the "Default" profile
                    List<Entry> old = GSON.fromJson(root, new TypeToken<List<Entry>>() {}.getType());
                    Profile p = new Profile();
                    if (old != null) p.entries = old;
                    data.profiles.add(p);
                } else {
                    Data d = GSON.fromJson(root, Data.class);
                    if (d != null) data = d;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        ensureValid();
        rebuild();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /** Save + rebuild lookups (enough for inventory-only changes). */
    public static void saveAndRebuild() {
        save();
        rebuild();
    }

    /** Master on/off. Returns the new state. */
    public static boolean toggleEnabled() {
        data.settings.enabled = !data.settings.enabled;
        apply();
        return data.settings.enabled;
    }

    /** Save, rebuild, and re-mesh loaded chunks so world blocks update. */
    public static void apply() {
        saveAndRebuild();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.worldRenderer != null && mc.world != null) mc.worldRenderer.reload();
    }
}
