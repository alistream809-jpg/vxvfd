package com.ultimateeconomy.price;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public enum ShopCategory {
    BLOCKS("Blocks", Items.GRASS_BLOCK, ChatFormatting.GREEN),
    ORES("Ores & Minerals", Items.DIAMOND, ChatFormatting.AQUA),
    TOOLS("Tools", Items.IRON_PICKAXE, ChatFormatting.YELLOW),
    WEAPONS("Weapons", Items.IRON_SWORD, ChatFormatting.RED),
    ARMOR("Armor", Items.IRON_CHESTPLATE, ChatFormatting.WHITE),
    FOOD("Food", Items.COOKED_BEEF, ChatFormatting.GOLD),
    FARMING("Farming", Items.WHEAT, ChatFormatting.DARK_GREEN),
    REDSTONE("Redstone", Items.REDSTONE, ChatFormatting.DARK_RED),
    DECORATION("Decoration", Items.PAINTING, ChatFormatting.LIGHT_PURPLE),
    TRANSPORT("Transportation", Items.MINECART, ChatFormatting.BLUE),
    MISC("Miscellaneous", Items.ENDER_PEARL, ChatFormatting.GRAY);

    public final String label;
    public final Item icon;
    public final ChatFormatting color;

    ShopCategory(String label, Item icon, ChatFormatting color) {
        this.label = label;
        this.icon = icon;
        this.color = color;
    }

    private static Set<String> set(String... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static boolean endsWithAny(String s, String... suffixes) {
        for (String x : suffixes) if (s.endsWith(x)) return true;
        return false;
    }

    private static final Set<String> TRANSPORT_IDS = set("saddle", "elytra", "carrot_on_a_stick",
            "warped_fungus_on_a_stick", "lead", "rail", "powered_rail", "detector_rail", "activator_rail");

    private static final Set<String> TOOL_IDS = set("clock", "compass", "recovery_compass", "name_tag",
            "spyglass", "brush", "shears", "flint_and_steel", "fishing_rod");

    private static final Set<String> ORE_IDS = set("coal", "charcoal", "iron_ingot", "gold_ingot", "copper_ingot",
            "netherite_ingot", "netherite_scrap", "diamond", "emerald", "lapis_lazuli", "quartz", "amethyst_shard",
            "iron_nugget", "gold_nugget", "iron_block", "gold_block", "copper_block", "diamond_block",
            "emerald_block", "lapis_block", "coal_block", "netherite_block", "ancient_debris",
            "glowstone_dust", "prismarine_shard", "prismarine_crystals", "amethyst_block");

    private static final Set<String> REDSTONE_IDS = set("redstone", "redstone_block", "redstone_torch",
            "redstone_lamp", "repeater", "comparator", "observer", "piston", "sticky_piston", "hopper", "dropper",
            "dispenser", "lever", "tripwire_hook", "target", "daylight_detector", "note_block", "tnt", "slime_block",
            "honey_block", "sculk_sensor", "calibrated_sculk_sensor", "sculk_shrieker", "lightning_rod", "jukebox",
            "iron_door", "iron_trapdoor", "light_weighted_pressure_plate", "heavy_weighted_pressure_plate",
            "slime_ball", "gunpowder");

    private static final Set<String> FARMING_IDS = set("wheat", "wheat_seeds", "beetroot_seeds", "pumpkin_seeds",
            "melon_seeds", "torchflower_seeds", "pitcher_pod", "carrot", "potato", "beetroot", "sweet_berries",
            "glow_berries", "sugar_cane", "bamboo", "cactus", "cocoa_beans", "nether_wart", "brown_mushroom",
            "red_mushroom", "crimson_fungus", "warped_fungus", "kelp", "sea_pickle", "hay_block", "pumpkin",
            "melon", "bone_meal", "mangrove_propagule", "azalea", "flowering_azalea", "lily_pad", "vine",
            "glow_lichen", "big_dripleaf", "small_dripleaf", "sniffer_egg", "turtle_egg", "honeycomb", "beehive",
            "bee_nest", "chorus_flower", "chorus_fruit", "egg", "sugar", "bone", "composter", "hanging_roots",
            "spore_blossom", "moss_block", "moss_carpet");

    private static final Set<String> FOOD_IDS = set("cake", "milk_bucket");

    private static final Set<String> DECOR_IDS = set("torch", "soul_torch", "lantern", "soul_lantern", "campfire",
            "soul_campfire", "end_rod", "jack_o_lantern", "carved_pumpkin", "shroomlight", "sea_lantern",
            "painting", "item_frame", "glow_item_frame", "armor_stand", "flower_pot", "decorated_pot", "bookshelf",
            "chiseled_bookshelf", "chain", "bell", "cobweb", "grass", "tall_grass", "fern", "large_fern",
            "dead_bush", "seagrass", "dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip",
            "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley",
            "wither_rose", "sunflower", "lilac", "rose_bush", "peony", "torchflower", "pitcher_plant",
            "small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "amethyst_cluster", "dragon_head",
            "dragon_egg", "tinted_glass", "glass", "terracotta", "flowering_azalea_leaves");

    private static final Set<String> MISC_BLOCK_IDS = set("crafting_table", "furnace", "blast_furnace", "smoker",
            "anvil", "chipped_anvil", "damaged_anvil", "enchanting_table", "brewing_stand", "cauldron", "grindstone",
            "loom", "stonecutter", "cartography_table", "smithing_table", "fletching_table", "barrel", "chest",
            "trapped_chest", "ender_chest", "beacon", "conduit", "respawn_anchor", "lodestone", "lectern",
            "spawner");

    public static ShopCategory of(Item item, String p) {
        if (TRANSPORT_IDS.contains(p) || endsWithAny(p, "_boat", "_raft", "_chest_raft", "minecart", "_rail")) {
            return TRANSPORT;
        }
        if (item instanceof ArmorItem || item instanceof HorseArmorItem) return ARMOR;
        if (item instanceof SwordItem || item instanceof BowItem || item instanceof CrossbowItem
                || item instanceof TridentItem || item instanceof ArrowItem || item instanceof ShieldItem) {
            return WEAPONS;
        }
        if (item instanceof DiggerItem || item instanceof ShearsItem || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem || item instanceof BrushItem || item instanceof SpyglassItem
                || item instanceof BucketItem || item instanceof CompassItem
                || TOOL_IDS.contains(p) || p.endsWith("_bucket")) {
            return TOOLS;
        }
        if (ORE_IDS.contains(p) || p.endsWith("_ore") || p.startsWith("raw_")) return ORES;
        if (REDSTONE_IDS.contains(p) || endsWithAny(p, "_pressure_plate", "_button")) return REDSTONE;
        if (FARMING_IDS.contains(p) || endsWithAny(p, "_sapling", "_seeds")) return FARMING;
        if (item.isEdible() || FOOD_IDS.contains(p)) return FOOD;
        if (MISC_BLOCK_IDS.contains(p) || p.endsWith("shulker_box")) return MISC;
        if (DECOR_IDS.contains(p) || endsWithAny(p, "_banner", "_bed", "_carpet", "_candle", "_head", "_skull",
                "_sign", "_hanging_sign", "_glass_pane", "_coral", "_coral_fan", "_banner_pattern",
                "_pottery_sherd", "_glazed_terracotta") || p.equals("candle") || p.equals("glass_pane")) {
            return DECORATION;
        }
        if (item instanceof BlockItem) return BLOCKS;
        return MISC;
    }
}
