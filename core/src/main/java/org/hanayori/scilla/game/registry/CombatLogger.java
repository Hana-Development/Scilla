package org.hanayori.scilla.game.registry;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.Snapshot;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Objects;
import java.util.UUID;

public class CombatLogger {

    public static final MetaKey<UUID> COMBAT_LOGGER_KEY = MetaKey.create("scilla:combat-logger", UUID.class);

    @Getter
    private final String playerName;

    @Getter
    private final UUID playerUniqueId;

    @Setter
    @Getter
    private String nameFormat;

    @Getter
    private Villager spawnedEntity;

    public CombatLogger(Player player) {
        this.nameFormat = "<yellow>%s";
        this.playerName = player.getName();
        this.playerUniqueId = player.getUniqueId();
        Scilla.getService(GameService.class).getCombatLoggerCooldown().addCooldown(this);
    }

    public void spawn(Location location) {
        World world = Objects.requireNonNull(location.getWorld(), "Cannot spawn Combat Logger in null world");

        Villager entity = world.spawn(location, Villager.class);

        Metadata.provideForEntity(entity).put(COMBAT_LOGGER_KEY, this.playerUniqueId);
        Scilla.getService(GameService.class).getRegistry().getCombatLoggers().put(entity.getUniqueId(), this);

        entity.customName(TextUtil.colorize(this.nameFormat));
        entity.setCustomNameVisible(true);
        entity.setPersistent(true);
        entity.setCanPickupItems(false);
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 254));

        this.spawnedEntity = entity;
    }

    public void remove() {
        if (!spawnedEntity.isDead() && spawnedEntity.isValid()) {
            Location location = spawnedEntity.getLocation().clone();
            GameService gameService = Scilla.getService(GameService.class);
            ScenarioService scenarioService = Scilla.getService(ScenarioService.class);

            gameService.getRegistry().getCombatLoggers().remove(spawnedEntity.getUniqueId());
            Metadata.clearEntity(spawnedEntity.getUniqueId());

            Schedulers.getGlobalScheduler().run(() -> {
                spawnedEntity.remove();

                dropInventory();
                UHCUtils.dropItem(location, GoldenHead.getItem());
                scenarioService.dropScenarioItems(location);
            });

            gameService.disqualifyPlayer(playerUniqueId);
        }
    }

    public void dropInventory() {
        Snapshot snapshot = Metadata.provideForPlayer(playerUniqueId).getOrThrow(KeyEx.SNAPSHOT_KEY);
        ItemStack[] inventory = snapshot.getItems();
        ItemStack[] armor = snapshot.getArmors();

        for (ItemStack item : inventory) {
            if (ItemStackUtils.isNull(item)) continue;
            UHCUtils.dropItem(spawnedEntity.getLocation(), item);
        }

        for (ItemStack item : armor) {
            if (ItemStackUtils.isNull(item)) continue;
            UHCUtils.dropItem(spawnedEntity.getLocation(), item);
        }
    }
}
