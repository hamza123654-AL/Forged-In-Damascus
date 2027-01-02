package net.hamzahimself.forgedindamascus;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();

    private static final String TRANSLATION_PREFIX = "forgedindamascus.configuration.";

    public static ModConfigSpec SERVER_CONFIG;

    public static final String CATEGORY_COMBAT = "combat";
    public static ModConfigSpec.IntValue IGNITE_SECONDS;
    public static ModConfigSpec.DoubleValue FIRE_BURST_DAMAGE;

    public static final String CATEGORY_FLAMING_SWORD = "flaming_sword";
    public static ModConfigSpec.IntValue FLAMING_SWORD_OVERHEAT_DURATION_TICKS;
    public static ModConfigSpec.IntValue FLAMING_SWORD_COOLDOWN_TICKS;
    public static ModConfigSpec.IntValue FLAMING_SWORD_OVERHEAT_DAMAGE_PERCENT;
    public static ModConfigSpec.IntValue FLAMING_SWORD_OVERHEAT_SPEED_PERCENT;

    public static final String CATEGORY_FLAMING_PICKAXE = "flaming_pickaxe";
    public static ModConfigSpec.IntValue FLAMING_PICKAXE_TOGGLE_COOLDOWN_TICKS;

    public static final String CATEGORY_STAR_SWORD = "star_sword";
    public static ModConfigSpec.IntValue STAR_SWORD_CHARGE_TICKS;
    public static ModConfigSpec.IntValue STAR_SWORD_COOLDOWN_TICKS;
    public static ModConfigSpec.IntValue ENDER_SWORD_COOLDOWN_TICKS;
    public static ModConfigSpec.IntValue ENDER_SWORD_RANGE;
    public static ModConfigSpec.IntValue ENDER_PICKAXE_RANGE;
    public static ModConfigSpec.DoubleValue ENDER_PICKAXE_SPEED;
    public static ModConfigSpec.IntValue ENDER_SWORD_BOOST_PERCENT;
    public static ModConfigSpec.IntValue ENDER_SWORD_BOOST_TICKS;

    // tooltips can run before the server config loads
    public static int orDefault(ModConfigSpec.IntValue value) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return value.getDefault();
        }
    }
    public static ModConfigSpec.DoubleValue STAR_SWORD_LANCE_DAMAGE;
    public static ModConfigSpec.DoubleValue STAR_SWORD_LANCE_MAX_SIZE;
    public static ModConfigSpec.DoubleValue STAR_SWORD_LANCE_EXPLOSION_POWER;
    public static ModConfigSpec.DoubleValue STAR_SWORD_EXPLOSION_MIN_SIZE;
    public static ModConfigSpec.IntValue STAR_SWORD_EXPLOSION_DAMAGE_PERCENT;

    public static final String CATEGORY_DYNAMITE = "dynamite";
    public static ModConfigSpec.DoubleValue DYNAMITE_EXPLOSION_POWER;

    public static final String CATEGORY_EXPLOSIVE_SPEAR = "explosive_spear";
    public static ModConfigSpec.DoubleValue EXPLOSIVE_SPEAR_BASE_EXPLOSION_POWER;
    public static ModConfigSpec.DoubleValue EXPLOSIVE_SPEAR_DAMAGE_TO_POWER_RATIO;
    public static ModConfigSpec.DoubleValue EXPLOSIVE_SPEAR_MAX_EXPLOSION_POWER;
    public static ModConfigSpec.DoubleValue EXPLOSIVE_SPEAR_KNOCKBACK_STRENGTH;

    public static final String CATEGORY_AQUATIC_SPEAR = "aquatic_spear";
    public static ModConfigSpec.DoubleValue AQUATIC_SPEAR_UNDERWATER_DAMAGE_BONUS_PERCENT;
    public static ModConfigSpec.DoubleValue AQUATIC_SPEAR_ACCELERATION;
    public static ModConfigSpec.IntValue AQUATIC_SPEAR_DURABILITY_COST_PER_SECOND;

    public static final String CATEGORY_SPONGE_BALL = "sponge_ball";
    public static ModConfigSpec.IntValue SPONGE_BALL_ABSORPTION_RADIUS;
    public static ModConfigSpec.IntValue SPONGE_BALL_MAX_ABSORBED_WATER;

    public static void register(ModContainer container) {
        combatConfig();
        flamingSwordConfig();
        flamingPickaxeConfig();
        starSwordConfig();
        enderSwordConfig();
        enderPickaxeConfig();
        dynamiteConfig();
        explosiveSpearConfig();
        aquaticSpearConfig();
        spongeBallConfig();
        SERVER_CONFIG = SERVER_BUILDER.build();
        container.registerConfig(ModConfig.Type.SERVER, SERVER_CONFIG);
    }

    private static String translation(String category, String key) {
        return key == null ? TRANSLATION_PREFIX + category : TRANSLATION_PREFIX + category + "." + key;
    }

    private static void combatConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_COMBAT, null))
                .comment("Settings shared by all fire-based weapons (Flaming Damascus Sword, Flaming Damascus Steel Pickaxe, Molotov Cocktail)")
                .push(CATEGORY_COMBAT);
        IGNITE_SECONDS = SERVER_BUILDER.translation(translation(CATEGORY_COMBAT, "ignite_seconds"))
                .comment("How many seconds a target is set on fire for when hit by a flaming weapon. 20 ticks = 1 second internally, this value is in seconds.")
                .defineInRange("ignite_seconds", 8, 0, 60);
        FIRE_BURST_DAMAGE = SERVER_BUILDER.translation(translation(CATEGORY_COMBAT, "fire_burst_damage"))
                .comment("Extra damage dealt on hit instead of re-igniting, when the target is already burning for at least ignite_seconds more")
                .defineInRange("fire_burst_damage", 4.0, 0.0, 1000.0);
        SERVER_BUILDER.pop();
    }

    private static void flamingSwordConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_SWORD, null))
                .comment("Flaming Damascus Sword overheat ability settings")
                .push(CATEGORY_FLAMING_SWORD);
        FLAMING_SWORD_OVERHEAT_DURATION_TICKS = SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_SWORD, "overheat_duration_ticks"))
                .comment("How long the Flaming Damascus Sword stays overheated after right-click, in ticks (20 ticks = 1 second)")
                .defineInRange("overheat_duration_ticks", 200, 1, Integer.MAX_VALUE);
        FLAMING_SWORD_COOLDOWN_TICKS = SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_SWORD, "cooldown_ticks"))
                .comment("How long the Flaming Damascus Sword is on cooldown after overheating ends, in ticks (20 ticks = 1 second)")
                .defineInRange("cooldown_ticks", 3000, 0, Integer.MAX_VALUE);
        FLAMING_SWORD_OVERHEAT_DAMAGE_PERCENT = SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_SWORD, "overheat_damage_percent"))
                .comment("Extra attack damage while overheated, in percent")
                .defineInRange("overheat_damage_percent", 50, 0, 1000);
        FLAMING_SWORD_OVERHEAT_SPEED_PERCENT = SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_SWORD, "overheat_speed_percent"))
                .comment("Extra attack speed while overheated, in percent")
                .defineInRange("overheat_speed_percent", 25, 0, 500);
        SERVER_BUILDER.pop();
    }

    private static void flamingPickaxeConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_PICKAXE, null))
                .comment("Flaming Damascus Steel Pickaxe smelting toggle settings")
                .push(CATEGORY_FLAMING_PICKAXE);
        FLAMING_PICKAXE_TOGGLE_COOLDOWN_TICKS = SERVER_BUILDER.translation(translation(CATEGORY_FLAMING_PICKAXE, "toggle_cooldown_ticks"))
                .comment("Minimum ticks between toggling the smelting state, to prevent spam-clicking (20 ticks = 1 second)")
                .defineInRange("toggle_cooldown_ticks", 30, 0, Integer.MAX_VALUE);
        SERVER_BUILDER.pop();
    }

    private static void enderSwordConfig() {
        SERVER_BUILDER.translation(translation("ender_sword", null))
                .comment("Ender Damascus Sword settings")
                .push("ender_sword");
        ENDER_SWORD_COOLDOWN_TICKS = SERVER_BUILDER.translation(translation("ender_sword", "cooldown_ticks"))
                .comment("Teleport cooldown, in ticks (20 ticks = 1 second)")
                .defineInRange("cooldown_ticks", 200, 0, Integer.MAX_VALUE);
        ENDER_SWORD_RANGE = SERVER_BUILDER.translation(translation("ender_sword", "range"))
                .comment("Teleport range, in blocks")
                .defineInRange("range", 16, 4, 64);
        ENDER_SWORD_BOOST_PERCENT = SERVER_BUILDER.translation(translation("ender_sword", "boost_percent"))
                .comment("Extra attack damage after teleporting, in percent")
                .defineInRange("boost_percent", 10, 0, 1000);
        ENDER_SWORD_BOOST_TICKS = SERVER_BUILDER.translation(translation("ender_sword", "boost_ticks"))
                .comment("How long the boost lasts, in ticks (20 ticks = 1 second)")
                .defineInRange("boost_ticks", 80, 0, 1200);
        SERVER_BUILDER.pop();
    }

    private static void enderPickaxeConfig() {
        SERVER_BUILDER.translation(translation("ender_pickaxe", null)).push("ender_pickaxe");
        ENDER_PICKAXE_RANGE = SERVER_BUILDER.translation(translation("ender_pickaxe", "range"))
                .comment("Spectral pickaxe range, in blocks")
                .defineInRange("range", 32, 4, 64);
        ENDER_PICKAXE_SPEED = SERVER_BUILDER.translation(translation("ender_pickaxe", "speed"))
                .comment("Spectral pickaxe flight speed, in blocks per tick")
                .defineInRange("speed", 1.2, 0.1, 5.0);
        SERVER_BUILDER.pop();
    }

    private static void starSwordConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, null))
                .comment("Star Infused Damascus Sword settings")
                .push(CATEGORY_STAR_SWORD);
        STAR_SWORD_CHARGE_TICKS = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "charge_ticks"))
                .comment("Ticks of holding right click for a full charge (20 ticks = 1 second)")
                .defineInRange("charge_ticks", 30, 1, 1200);
        STAR_SWORD_COOLDOWN_TICKS = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "cooldown_ticks"))
                .comment("Cooldown after each Star Lance, in ticks (20 ticks = 1 second)")
                .defineInRange("cooldown_ticks", 300, 0, Integer.MAX_VALUE);
        STAR_SWORD_LANCE_DAMAGE = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "lance_damage"))
                .comment("Direct hit damage at full charge, scales down with charge")
                .defineInRange("lance_damage", 60.0, 0.0, 1000.0);
        STAR_SWORD_LANCE_MAX_SIZE = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "lance_max_size"))
                .comment("Length of a fully charged lance, in blocks")
                .defineInRange("lance_max_size", 4.0, 1.0, 6.0);
        STAR_SWORD_LANCE_EXPLOSION_POWER = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "lance_explosion_power"))
                .comment("Explosion radius at full charge, scales down with charge")
                .defineInRange("lance_explosion_power", 6.0, 0.0, 100.0);
        STAR_SWORD_EXPLOSION_MIN_SIZE = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "explosion_min_size"))
                .comment("Lances smaller than this don't explode")
                .defineInRange("explosion_min_size", 3.0, 0.0, 6.0);
        STAR_SWORD_EXPLOSION_DAMAGE_PERCENT = SERVER_BUILDER.translation(translation(CATEGORY_STAR_SWORD, "explosion_damage_percent"))
                .comment("Explosion damage at its center, as a percent of the lance damage")
                .defineInRange("explosion_damage_percent", 30, 0, 1000);
        SERVER_BUILDER.pop();
    }

    private static void dynamiteConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_DYNAMITE, null))
                .comment("Dynamite settings")
                .push(CATEGORY_DYNAMITE);
        DYNAMITE_EXPLOSION_POWER = SERVER_BUILDER.translation(translation(CATEGORY_DYNAMITE, "explosion_power"))
                .comment("Explosion power of thrown Dynamite (for reference, vanilla TNT is 4.0)")
                .defineInRange("explosion_power", 4.0, 0.0, 100.0);
        SERVER_BUILDER.pop();
    }

    private static void explosiveSpearConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_EXPLOSIVE_SPEAR, null))
                .comment("Explosive Damascus Steel Spear settings. The spear's charge attack explodes on hit: " +
                        "the explosion never breaks blocks, never destroys dropped items, and never damages the wielder.")
                .push(CATEGORY_EXPLOSIVE_SPEAR);
        EXPLOSIVE_SPEAR_BASE_EXPLOSION_POWER = SERVER_BUILDER.translation(translation(CATEGORY_EXPLOSIVE_SPEAR, "base_explosion_power"))
                .comment("Explosion power with a charge attack that deals 0 damage (a fresh, un-scaled explosion)")
                .defineInRange("base_explosion_power", 1.5, 0.0, 100.0);
        EXPLOSIVE_SPEAR_DAMAGE_TO_POWER_RATIO = SERVER_BUILDER.translation(translation(CATEGORY_EXPLOSIVE_SPEAR, "damage_to_power_ratio"))
                .comment("Additional explosion power granted per point of charge-attack damage dealt")
                .defineInRange("damage_to_power_ratio", 0.15, 0.0, 10.0);
        EXPLOSIVE_SPEAR_MAX_EXPLOSION_POWER = SERVER_BUILDER.translation(translation(CATEGORY_EXPLOSIVE_SPEAR, "max_explosion_power"))
                .comment("Hard cap on explosion power, regardless of how much charge damage was dealt")
                .defineInRange("max_explosion_power", 6.0, 0.0, 100.0);
        EXPLOSIVE_SPEAR_KNOCKBACK_STRENGTH = SERVER_BUILDER.translation(translation(CATEGORY_EXPLOSIVE_SPEAR, "knockback_strength"))
                .comment("How hard the explosion launches nearby entities away from its center")
                .defineInRange("knockback_strength", 1.2, 0.0, 10.0);
        SERVER_BUILDER.pop();
    }

    private static void aquaticSpearConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_AQUATIC_SPEAR, null))
                .comment("Aquatic Damascus Steel Spear settings. Charging underwater accelerates the wielder " +
                        "in their look direction and grants bonus damage, at the cost of durability.")
                .push(CATEGORY_AQUATIC_SPEAR);
        AQUATIC_SPEAR_UNDERWATER_DAMAGE_BONUS_PERCENT = SERVER_BUILDER.translation(translation(CATEGORY_AQUATIC_SPEAR, "underwater_damage_bonus_percent"))
                .comment("Percentage damage bonus applied to the charge attack while underwater (e.g. 25 = +25% damage)")
                .defineInRange("underwater_damage_bonus_percent", 25.0, 0.0, 1000.0);
        AQUATIC_SPEAR_ACCELERATION = SERVER_BUILDER.translation(translation(CATEGORY_AQUATIC_SPEAR, "acceleration"))
                .comment("Velocity added per tick, in the player's look direction, while charging underwater")
                .defineInRange("acceleration", 0.10, 0.0, 5.0);
        AQUATIC_SPEAR_DURABILITY_COST_PER_SECOND = SERVER_BUILDER.translation(translation(CATEGORY_AQUATIC_SPEAR, "durability_cost_per_second"))
                .comment("Durability damage taken by the spear for every full second spent accelerating underwater")
                .defineInRange("durability_cost_per_second", 1, 0, 100);
        SERVER_BUILDER.pop();
    }

    private static void spongeBallConfig() {
        SERVER_BUILDER.translation(translation(CATEGORY_SPONGE_BALL, null))
                .comment("Sponge Ball settings. While flying, it absorbs (removes) nearby water blocks until it " +
                        "either hits its absorption cap or hits a block, then falls as a Wet Sponge Ball item.")
                .push(CATEGORY_SPONGE_BALL);
        SPONGE_BALL_ABSORPTION_RADIUS = SERVER_BUILDER.translation(translation(CATEGORY_SPONGE_BALL, "absorption_radius"))
                .comment("Radius (in blocks) around the ball, checked every tick, for water blocks to absorb")
                .defineInRange("absorption_radius", 2, 1, 8);
        SPONGE_BALL_MAX_ABSORBED_WATER = SERVER_BUILDER.translation(translation(CATEGORY_SPONGE_BALL, "max_absorbed_water"))
                .comment("Maximum total number of water blocks the ball can absorb before it converts to a Wet Sponge Ball")
                .defineInRange("max_absorbed_water", 96, 1, 100000);
        SERVER_BUILDER.pop();
    }
}
