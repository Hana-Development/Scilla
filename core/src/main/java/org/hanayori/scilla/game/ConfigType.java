package org.hanayori.scilla.game;

import org.bukkit.Material;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Configurable UHC game setting keys.
 */
public enum ConfigType {
    GAME_TYPE(
            Material.NAME_TAG,
            Integer.class,
            (game, val) -> game.setMaxTeamSize((int) val),
            GameSetting::getTeamSize),
    FINAL_HEAL(
            Material.GLISTERING_MELON_SLICE,
            Integer.class,
            (game, val) -> game.setFinalHeal((int) val),
            GameSetting::getFinalHeal),
    GRACE_PERIOD(
            Material.DIAMOND_SWORD,
            Integer.class,
            (game, val) -> game.setGracePeriod((int) val),
            GameSetting::getGracePeriod),
    BORDER_SIZE(
            Material.BEDROCK,
            Integer.class,
            (game, val) -> game.setBorderSize((int) val),
            GameSetting::getBorderSize),
    FIRST_SHRINK(
            Material.COBBLESTONE_WALL,
            Integer.class,
            (game, val) -> game.setFirstShrink((int) val),
            GameSetting::getFirstShrink),
    APPLE_RATE(
            Material.APPLE,
            Integer.class,
            (game, val) -> game.setAppleRate((int) val),
            GameSetting::getAppleRate),

    SHEARS(Material.SHEARS, Boolean.class, (game, val) -> game.setShears((boolean) val), GameSetting::isShears),
    NETHER(Material.NETHERRACK, Boolean.class, (game, val) -> game.setNether((boolean) val), GameSetting::isNether),
    NETHER_TIME(
            Material.NETHER_BRICK_FENCE,
            Integer.class,
            (game, val) -> game.setNetherTime((int) val),
            GameSetting::getNetherTime),
    BED_BOMB(Material.RED_BED, Boolean.class, (game, val) -> game.setBedBomb((boolean) val), GameSetting::isBedBomb),
    GOD_APPLE(
            Material.ENCHANTED_GOLDEN_APPLE,
            Boolean.class,
            (game, val) -> game.setGodApple((boolean) val),
            GameSetting::isGodApple),
    LAST_BORDER_FLAT(
            Material.GRASS_BLOCK,
            Boolean.class,
            (game, val) -> game.setLastBorderFlat((boolean) val),
            GameSetting::isLastBorderFlat),
    LATE_SCATTER(
            Material.CLOCK,
            Boolean.class,
            (game, val) -> game.setLateScatter((boolean) val),
            GameSetting::isLateScatter),
    PEARL_DAMAGE(
            Material.ENDER_PEARL,
            Boolean.class,
            (game, val) -> game.setPearlDamage((boolean) val),
            GameSetting::isPearlDamage),
    CHAT_BEFORE_PVP(
            Material.OAK_SIGN,
            Boolean.class,
            (game, val) -> game.setChatBeforePvp((boolean) val),
            GameSetting::isChatBeforePvp),

    SPEED_1(Material.POTION, Boolean.class, (game, val) -> game.setSpeed1((boolean) val), GameSetting::isSpeed1),
    SPEED_2(Material.POTION, Boolean.class, (game, val) -> game.setSpeed2((boolean) val), GameSetting::isSpeed2),
    STRENGTH_1(
            Material.POTION, Boolean.class, (game, val) -> game.setStrength1((boolean) val), GameSetting::isStrength1),
    STRENGTH_2(
            Material.POTION, Boolean.class, (game, val) -> game.setStrength2((boolean) val), GameSetting::isStrength2),
    POISON(Material.POTION, Boolean.class, (game, val) -> game.setPoison((boolean) val), GameSetting::isPoison),
    INVISIBLE(
            Material.POTION, Boolean.class, (game, val) -> game.setInvisible((boolean) val), GameSetting::isInvisible);

    private final Material material;
    private final Class<?> expectedType;
    private final BiConsumer<GameSetting, Object> applier;
    private final Function<GameSetting, Object> extractor;

    ConfigType(
            Material material,
            Class<?> expectedType,
            BiConsumer<GameSetting, Object> applier,
            Function<GameSetting, Object> extractor) {
        this.material = material;
        this.expectedType = expectedType;
        this.applier = applier;
        this.extractor = extractor;
    }

    /**
     * @return the icon material used to represent this setting in menus
     */
    public Material getMaterial() {
        return this.material;
    }

    /**
     * @return the Java type expected by {@link #apply(GameSetting, Object)}
     */
    public Class<?> getExpectedType() {
        return this.expectedType;
    }

    /**
     * Applies the given value to the provided game settings.
     *
     * @param setting the settings instance to modify
     * @param value   the new value, must match {@link #getExpectedType()}
     * @throws IllegalArgumentException if {@code value} is not an instance of {@link #getExpectedType()}
     */
    public void apply(GameSetting setting, Object value) {
        if (!expectedType.isInstance(value)) {
            throw new IllegalArgumentException(
                    "Expected " + expectedType.getSimpleName() + " but got " + value.getClass().getSimpleName());
        }
        applier.accept(setting, value);
    }

    /**
     * Reads the current value of this setting from the provided game settings.
     *
     * @param setting the settings instance to read from
     * @return the current setting value
     */
    public Object get(GameSetting setting) {
        return extractor.apply(setting);
    }
}
