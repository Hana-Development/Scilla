package org.hanayori.scilla.game.registry;

import org.hanayori.scilla.game.UHCPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.game.Snapshot;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Objects;
import java.util.UUID;

public class CombatLogger {

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Getter
    private final String playerName;

    @Getter
    private final UUID playerUniqueId;

    @Setter
    @Getter
    private String nameFormat;

    @Getter
    private volatile Villager spawnedEntity;

    public CombatLogger(Player player) {
        this.nameFormat = "<yellow>%s";
        this.playerName = player.getName();
        this.playerUniqueId = player.getUniqueId();
        gameService.getCombatLoggerCooldown().addCooldown(this);
    }

    public void spawn(Location location) {
        World world = Objects.requireNonNull(location.getWorld(), "Cannot spawn Combat Logger in null world");

        Villager entity = world.spawn(location, Villager.class);

        gameService.getRegistry().getCombatLoggers().put(entity.getUniqueId(), this);

        entity.customName(TextUtil.colorize(this.nameFormat));
        entity.setCustomNameVisible(true);
        entity.setPersistent(true);
        entity.setCanPickupItems(false);
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 254));

        this.spawnedEntity = entity;
        keepLoaded(location);
    }

    /** An unloaded logger could not time out, be moved by the border or be replaced by its returning player. */
    // ponytail: chunks stay loaded until the server restarts after the game, release them if games get very large
    public static void keepLoaded(Location location) {
        location.getWorld()
                .addPluginChunkTicket(location.getBlockX() >> 4, location.getBlockZ() >> 4, Scilla.getInstance());
    }

    public void remove() {
        Schedulers.getEntityScheduler(spawnedEntity).execute(this::disqualify);
    }

    private void disqualify() {
        if (!spawnedEntity.isDead() && spawnedEntity.isValid()) {
            Location location = spawnedEntity.getLocation().clone();

            gameService.getRegistry().getCombatLoggers().remove(spawnedEntity.getUniqueId());

            // Before removing the entity: a rejoining player checks whether they are still alive once it is gone.
            gameService.disqualifyPlayer(playerUniqueId);

            spawnedEntity.remove();

            dropInventory();
            UHCUtils.dropItem(location, GoldenHead.getItem());
            scenarioService.dropScenarioItems(location);
        }
    }

    public void dropInventory() {
        Snapshot snapshot = UHCPlayer.of(playerUniqueId).getSnapshot();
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
