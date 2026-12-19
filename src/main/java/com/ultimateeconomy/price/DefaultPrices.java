package com.ultimateeconomy.price;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generates the default buy prices written to prices.json the first time the mod runs.
 * Explicit prices first, then recipe-style rules (stairs, slabs, tools, armor, dyed variants...),
 * then a per-category fallback. Server admins are expected to tune the generated file.
 */
public final class DefaultPrices {
    private DefaultPrices() {}

    private static final Map<String, Double> P = new HashMap<>();

    private static void p(double price, String... ids) {
        for (String id : ids) P.put(id, price);
    }

    private static final Set<String> EXCLUDED = new HashSet<>(Arrays.asList(
            "air", "bedrock", "barrier", "light", "structure_void", "structure_block", "jigsaw", "command_block",
            "chain_command_block", "repeating_command_block", "command_block_minecart", "debug_stick",
            "knowledge_book", "spawner", "end_portal_frame", "reinforced_deepslate", "budding_amethyst",
            "farmland", "dirt_path", "petrified_oak_slab", "chorus_plant", "frogspawn", "player_head",
            "written_book", "filled_map", "potion", "splash_potion", "lingering_potion", "tipped_arrow",
            "enchanted_book", "suspicious_stew", "firework_star", "firework_rocket", "suspicious_sand",
            "suspicious_gravel"));

    /** Items that cannot be obtained normally in survival or that need NBT data to be meaningful. */
    public static boolean isExcluded(String path) {
        return EXCLUDED.contains(path) || path.endsWith("_spawn_egg") || path.startsWith("infested_");
    }

    static {
        // ---- natural blocks
        p(5, "dirt"); p(6, "grass_block", "coarse_dirt"); p(8, "rooted_dirt", "podzol");
        p(12, "mycelium", "clay"); p(3, "clay_ball", "cobblestone", "netherrack", "string", "cobbled_deepslate");
        p(4, "stone", "sand", "gravel", "mud", "basalt", "pointed_dripstone");
        p(5, "red_sand", "granite", "diorite", "andesite", "deepslate", "tuff", "blackstone", "smooth_basalt");
        p(6, "smooth_stone", "stone_bricks", "polished_granite", "polished_diorite", "polished_andesite",
                "polished_deepslate", "polished_basalt", "polished_blackstone", "brick", "sandstone",
                "cut_sandstone", "red_sandstone", "cut_red_sandstone", "glass", "smooth_sandstone",
                "smooth_red_sandstone", "chiseled_sandstone", "chiseled_red_sandstone");
        p(7, "deepslate_bricks", "cracked_stone_bricks");
        p(8, "mossy_stone_bricks", "mossy_cobblestone", "chiseled_stone_bricks", "deepslate_tiles", "calcite",
                "dripstone_block", "packed_mud", "nether_bricks", "cracked_deepslate_bricks", "chiseled_deepslate",
                "soul_sand", "soul_soil", "chiseled_nether_bricks", "cracked_nether_bricks");
        p(9, "cracked_deepslate_tiles");
        p(10, "end_stone", "terracotta", "moss_block");
        p(12, "mud_bricks", "red_nether_bricks", "end_stone_bricks", "prismarine", "ice");
        p(15, "magma_block");
        p(20, "purpur_block", "purpur_pillar", "bone_block");
        p(26, "bricks");
        p(25, "sculk"); p(30, "glowstone", "prismarine_bricks"); p(35, "dark_prismarine");
        p(40, "packed_ice", "quartz_block", "quartz_bricks", "quartz_pillar", "chiseled_quartz_block",
                "smooth_quartz", "tinted_glass", "amethyst_block", "gilded_blackstone", "shroomlight");
        p(60, "sea_lantern", "honey_block", "honeycomb_block"); p(70, "obsidian"); p(100, "slime_block");
        p(140, "crying_obsidian"); p(150, "sponge", "wet_sponge", "sculk_catalyst"); p(200, "blue_ice");
        p(2, "snow"); p(6, "snow_block"); p(2, "glass_pane", "grass", "fern", "seagrass", "dead_bush", "kelp");
        p(3, "tall_grass", "large_fern"); p(6, "sculk_vein");
        p(1, "snowball");

        // ---- wood
        p(2.5, "bamboo_planks");
        p(6, "bamboo_mosaic"); p(12, "bamboo_block", "stripped_bamboo_block");
        p(1.5, "stick");

        // ---- ores & minerals
        p(14, "coal_ore"); p(18, "copper_ore"); p(22, "iron_ore"); p(45, "gold_ore"); p(35, "redstone_ore");
        p(60, "lapis_ore"); p(170, "diamond_ore"); p(120, "emerald_ore"); p(30, "nether_gold_ore");
        p(25, "nether_quartz_ore");
        p(20, "raw_iron"); p(32, "raw_gold"); p(12, "raw_copper");
        p(180, "raw_iron_block"); p(288, "raw_gold_block"); p(108, "raw_copper_block");
        p(10, "coal"); p(8, "charcoal"); p(90, "coal_block");
        p(25, "iron_ingot"); p(3, "iron_nugget"); p(225, "iron_block");
        p(40, "gold_ingot"); p(4.5, "gold_nugget"); p(360, "gold_block");
        p(12, "copper_ingot", "lapis_lazuli"); p(108, "copper_block", "copper", "lapis_block", "cut_copper");
        p(1000, "netherite_ingot"); p(240, "netherite_scrap"); p(9000, "netherite_block"); p(250, "ancient_debris");
        p(150, "diamond"); p(1350, "diamond_block"); p(100, "emerald"); p(900, "emerald_block");
        p(20, "quartz"); p(15, "amethyst_shard"); p(8, "glowstone_dust"); p(12, "prismarine_shard");
        p(15, "prismarine_crystals");
        p(20, "small_amethyst_bud"); p(40, "medium_amethyst_bud"); p(80, "large_amethyst_bud"); p(160, "amethyst_cluster");

        // ---- redstone
        p(12, "redstone"); p(108, "redstone_block"); p(14, "redstone_torch"); p(40, "repeater"); p(90, "comparator");
        p(70, "observer", "daylight_detector"); p(50, "piston"); p(60, "sticky_piston"); p(120, "hopper");
        p(30, "dropper", "note_block"); p(40, "dispenser", "lightning_rod"); p(4, "lever"); p(15, "tripwire_hook");
        p(80, "target"); p(190, "jukebox"); p(60, "redstone_lamp"); p(90, "tnt"); p(12, "slime_ball");
        p(10, "gunpowder"); p(120, "sculk_sensor"); p(150, "calibrated_sculk_sensor", "sculk_shrieker");
        p(150, "iron_door"); p(100, "iron_trapdoor"); p(90, "light_weighted_pressure_plate");
        p(55, "heavy_weighted_pressure_plate");

        // ---- transportation
        p(10, "rail"); p(45, "powered_rail"); p(30, "detector_rail", "activator_rail");
        p(125, "minecart"); p(140, "chest_minecart", "furnace_minecart"); p(250, "hopper_minecart");
        p(215, "tnt_minecart"); p(3000, "elytra"); p(300, "saddle"); p(40, "lead"); p(25, "carrot_on_a_stick",
                "warped_fungus_on_a_stick");

        // ---- tools / weapons
        p(75, "bucket"); p(80, "water_bucket", "milk_bucket", "powder_snow_bucket"); p(90, "lava_bucket",
                "cod_bucket", "salmon_bucket", "pufferfish_bucket", "tropical_fish_bucket", "tadpole_bucket");
        p(100, "axolotl_bucket");
        p(55, "shears"); p(60, "flint_and_steel", "shield"); p(20, "fishing_rod"); p(110, "compass");
        p(5800, "recovery_compass"); p(180, "clock"); p(130, "spyglass"); p(30, "brush"); p(150, "name_tag");
        p(40, "bow"); p(90, "crossbow"); p(3, "arrow"); p(8, "spectral_arrow"); p(1500, "trident");

        // ---- food
        p(8, "apple", "baked_potato"); p(10, "bread", "beef", "porkchop", "pufferfish"); p(4, "potato", "carrot",
                "beetroot", "cookie"); p(2, "poisonous_potato", "rotten_flesh", "dried_kelp"); p(55, "golden_carrot");
        p(330, "golden_apple"); p(4000, "enchanted_golden_apple"); p(18, "beetroot_soup", "cooked_beef",
                "cooked_porkchop", "pumpkin_pie"); p(8, "chicken", "rabbit", "salmon", "egg"); p(14, "cooked_chicken",
                "cooked_rabbit", "chorus_fruit"); p(16, "cooked_mutton", "mushroom_stew"); p(9, "mutton");
        p(10, "cooked_cod"); p(6, "cod", "tropical_fish"); p(12, "cooked_salmon"); p(40, "rabbit_stew");
        p(60, "cake"); p(3, "melon_slice", "sweet_berries", "sugar"); p(5, "glow_berries", "spider_eye");
        p(25, "honey_bottle");

        // ---- farming
        p(5, "wheat", "bone_meal"); p(2, "wheat_seeds", "beetroot_seeds"); p(3, "pumpkin_seeds", "melon_seeds",
                "bamboo"); p(10, "torchflower_seeds", "small_dripleaf", "sea_pickle", "mangrove_propagule");
        p(12, "pitcher_pod", "nether_wart", "crimson_fungus", "warped_fungus", "big_dripleaf", "pumpkin");
        p(4, "sugar_cane", "cactus", "vine"); p(6, "cocoa_beans", "brown_mushroom", "red_mushroom", "lily_pad");
        p(40, "hay_block"); p(14, "carved_pumpkin"); p(18, "melon", "azalea", "honeycomb"); p(20, "flowering_azalea");
        p(8, "glow_lichen"); p(500, "sniffer_egg"); p(120, "turtle_egg"); p(80, "beehive"); p(200, "bee_nest");
        p(12, "composter");

        // ---- decoration
        p(4, "dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip",
                "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "hanging_roots");
        p(8, "sunflower", "lilac", "rose_bush", "peony"); p(12, "torchflower"); p(20, "pitcher_plant", "painting");
        p(40, "spore_blossom", "glow_item_frame", "decorated_pot"); p(400, "wither_rose");
        p(3, "torch"); p(4, "soul_torch"); p(45, "lantern"); p(55, "soul_lantern"); p(25, "campfire", "end_rod",
                "armor_stand"); p(30, "soul_campfire"); p(18, "jack_o_lantern"); p(12, "item_frame");
        p(10, "flower_pot"); p(80, "bookshelf"); p(90, "chiseled_bookshelf"); p(15, "chain"); p(150, "bell");
        p(25, "cobweb"); p(7, "candle");

        // ---- misc items & stations
        p(120, "ender_pearl"); p(160, "ender_eye"); p(80, "blaze_rod"); p(40, "blaze_powder"); p(250, "ghast_tear");
        p(8000, "nether_star"); p(3000, "wither_skeleton_skull"); p(2500, "dragon_head"); p(10000, "dragon_egg");
        p(600, "end_crystal"); p(2500, "totem_of_undying"); p(1500, "heart_of_the_sea"); p(300, "nautilus_shell",
                "shulker_shell", "experience_bottle", "dragon_breath", "goat_horn", "disc_fragment_5");
        p(80, "scute"); p(60, "phantom_membrane"); p(90, "rabbit_foot"); p(8, "rabbit_hide", "glass_bottle");
        p(12, "leather"); p(4, "feather", "flint", "paper"); p(6, "bone"); p(20, "fire_charge"); p(14, "book");
        p(40, "writable_book", "magma_cream", "tinted_glass"); p(30, "glow_ink_sac"); p(10, "ink_sac");
        p(700, "echo_shard"); p(9000, "beacon"); p(3000, "conduit"); p(500, "enchanting_table");
        p(10, "crafting_table", "furnace"); p(160, "blast_furnace"); p(60, "smoker"); p(700, "anvil",
                "chipped_anvil", "damaged_anvil"); p(25, "grindstone"); p(20, "loom", "cartography_table",
                "fletching_table"); p(40, "stonecutter", "lectern"); p(120, "smithing_table"); p(14, "barrel");
        p(18, "chest"); p(20, "trapped_chest"); p(300, "ender_chest"); p(100, "brewing_stand"); p(75, "cauldron");
        p(800, "respawn_anchor"); p(600, "lodestone"); p(3, "ladder"); p(8, "scaffolding");
        p(500, "netherite_upgrade_smithing_template");
        p(1500, "music_disc_5"); p(500, "music_disc_pigstep"); p(400, "music_disc_otherside", "music_disc_relic");
        p(600, "creeper_head");
    }

    private static final Pattern GEAR = Pattern.compile(
            "^(wooden|stone|iron|golden|diamond|netherite|leather|chainmail)_(sword|pickaxe|axe|shovel|hoe|helmet|"
                    + "chestplate|leggings|boots)$");

    private static double materialUnit(String m) {
        return switch (m) {
            case "wooden", "stone" -> 3;
            case "iron" -> 25;
            case "golden" -> 40;
            case "diamond", "netherite" -> 150;
            case "leather" -> 12;
            case "chainmail" -> 20;
            default -> 10;
        };
    }

    private static int gearCount(String t) {
        return switch (t) {
            case "sword", "hoe" -> 2;
            case "pickaxe", "axe" -> 3;
            case "shovel" -> 1;
            case "helmet" -> 5;
            case "chestplate" -> 8;
            case "leggings" -> 7;
            case "boots" -> 4;
            default -> 3;
        };
    }

    private static int gearSticks(String t) {
        return switch (t) {
            case "sword" -> 1;
            case "pickaxe", "axe", "shovel", "hoe" -> 2;
            default -> 0;
        };
    }

    /** {suffix, price}: simple per-family prices. Longer/more specific suffixes first. */
    private static final Object[][] SUFFIX_PRICES = {
            {"_concrete_powder", 6.0}, {"_concrete", 7.0}, {"_glazed_terracotta", 14.0}, {"_terracotta", 10.0},
            {"_stained_glass_pane", 3.0}, {"_stained_glass", 10.0}, {"_shulker_box", 640.0}, {"_wool", 8.0},
            {"_carpet", 5.0}, {"_bed", 35.0}, {"_banner_pattern", 40.0}, {"_banner", 50.0}, {"_candle", 8.0},
            {"_dye", 5.0}, {"_sapling", 10.0}, {"_leaves", 3.0}, {"_pottery_sherd", 60.0},
            {"_smithing_template", 300.0}, {"_planks", 2.5}, {"_log", 8.0}, {"_wood", 8.0}, {"_stem", 8.0},
            {"_hyphae", 8.0}, {"_coral_block", 20.0}, {"_coral_fan", 10.0}, {"_coral", 15.0}, {"_head", 400.0},
            {"_skull", 400.0}
    };

    /** {suffix, factor}: price = price(base material) * factor. */
    private static final Object[][] DERIVED = {
            {"_stairs", 1.5}, {"_slab", 0.6}, {"_wall", 1.0}, {"_fence_gate", 2.0}, {"_fence", 1.6},
            {"_trapdoor", 3.2}, {"_door", 2.2}, {"_pressure_plate", 2.2}, {"_button", 1.0},
            {"_hanging_sign", 3.0}, {"_sign", 2.2}, {"_chest_boat", 8.0}, {"_chest_raft", 8.0}, {"_boat", 5.5},
            {"_raft", 5.5}
    };

    private static Double tryPrice(String path, int depth) {
        if (depth > 6) return null;
        Double e = P.get(path);
        if (e != null) return e;

        for (String prefix : new String[]{"waxed_", "exposed_", "weathered_", "oxidized_"}) {
            if (path.startsWith(prefix)) {
                Double base = tryPrice(path.substring(prefix.length()), depth + 1);
                return base == null ? null : base * (prefix.equals("waxed_") ? 1.1 : 1.0);
            }
        }
        if (path.startsWith("deepslate_") && path.endsWith("_ore")) {
            Double base = tryPrice(path.substring("deepslate_".length()), depth + 1);
            return base == null ? null : base + 5;
        }
        if (path.startsWith("music_disc_")) return 200.0;
        if (path.startsWith("stripped_") && (path.endsWith("_log") || path.endsWith("_wood"))) return 8.0;

        Matcher m = GEAR.matcher(path);
        if (m.matches()) {
            String mat = m.group(1);
            String type = m.group(2);
            double unit = mat.equals("netherite") ? 150 : materialUnit(mat);
            double price = unit * gearCount(type) + gearSticks(type) * 1.5;
            if (mat.equals("netherite")) price += 1000;
            return price;
        }
        if (path.equals("turtle_helmet")) return 400.0;
        if (path.endsWith("_horse_armor")) return path.startsWith("leather") ? 90.0 : 200.0;

        for (Object[] row : SUFFIX_PRICES) {
            if (path.endsWith((String) row[0])) return (Double) row[1];
        }
        for (Object[] row : DERIVED) {
            String suffix = (String) row[0];
            if (!path.endsWith(suffix)) continue;
            String name = path.substring(0, path.length() - suffix.length());
            for (String cand : new String[]{name + "_planks", name + "_block", name, name + "s", name + "_bricks"}) {
                Double base = tryPrice(cand, depth + 1);
                if (base != null) return base * (Double) row[1];
            }
            return null;
        }
        return null;
    }

    private static double fallback(ShopCategory c) {
        return switch (c) {
            case BLOCKS -> 6;
            case ORES -> 50;
            case TOOLS -> 40;
            case WEAPONS -> 60;
            case ARMOR -> 60;
            case FOOD -> 8;
            case FARMING -> 6;
            case REDSTONE -> 15;
            case DECORATION -> 12;
            case TRANSPORT -> 40;
            case MISC -> 20;
        };
    }

    public static double buy(String path, ShopCategory category) {
        Double v = tryPrice(path, 0);
        double price = v != null ? v : fallback(category);
        return Math.max(0.01, Math.round(price * 100.0) / 100.0);
    }
}
