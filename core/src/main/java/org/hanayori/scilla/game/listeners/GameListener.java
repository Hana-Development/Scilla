package org.hanayori.scilla.game.listeners;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.task.GameTask;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

public class GameListener implements Listener {

    private GameService gameService() {
        return Scilla.getService(GameService.class);
    }

    private ProfileService profileService() {
        return Scilla.getService(ProfileService.class);
    }

    private WorldService worldService() {
        return Scilla.getService(WorldService.class);
    }

    @EventHandler
    public void handlePrepareItemCraftEvent(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe == null) return;

        if (recipe.getResult().getType() == Material.ENCHANTED_GOLDEN_APPLE) {
            if (gameService().getGame().getSetting().isGodApple()) return;

            event.getInventory().setResult(null);
        }
    }

    @EventHandler
    public void handlePlayerInteractEvent(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        ItemStack item = PlayerUtils.getItemInHand(player);
        if (item == null || item.getType() != Material.POTION || !(item.getItemMeta() instanceof PotionMeta meta)) {
            return;
        }

        // Strength II etc. are base types (STRONG_*) on modern versions, not custom effects.
        PotionType base = meta.getBasePotionType();
        GameSetting setting = gameService().getGame().getSetting();
        boolean shouldRemove = Stream.concat(
                        meta.getCustomEffects().stream(),
                        base == null ? Stream.empty() : base.getPotionEffects().stream())
                .anyMatch(effect -> isPotionShouldRemove(setting, effect));

        if (shouldRemove) {
            event.setCancelled(true);
            PlayerUtils.setItemInHand(player, null);
            player.sendRichMessage("<red>This potion is not allowed!");
        }
    }

    private static boolean isPotionShouldRemove(GameSetting setting, PotionEffect effect) {
        PotionEffectType type = effect.getType();
        int level = effect.getAmplifier() + 1;

        if (type.equals(PotionEffectType.SPEED)) {
            return (level == 1 && !setting.isSpeed1()) || (level == 2 && !setting.isSpeed2());
        }
        if (type.equals(PotionEffectType.STRENGTH)) {
            return (level == 1 && !setting.isStrength1()) || (level == 2 && !setting.isStrength2());
        }
        if (type.equals(PotionEffectType.POISON)) {
            return !setting.isPoison();
        }
        if (type.equals(PotionEffectType.INVISIBILITY)) {
            return !setting.isInvisible();
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void handleAppleDrop(LeavesDecayEvent event) {
        GameSetting setting = gameService().getGame().getSetting();
        int rate = setting.getAppleRate();
        if (ThreadLocalRandom.current().nextInt(100) < rate) {
            Block block = event.getBlock();
            UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.APPLE));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleShears(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = PlayerUtils.getItemInHand(player);
        if (item == null || item.getType() != Material.SHEARS) return;

        Block block = event.getBlock();
        Material blockType = block.getType();
        if (Tag.LEAVES.isTagged(blockType)) {
            int rate = gameService().getGame().getSetting().getAppleRate();
            if (ThreadLocalRandom.current().nextInt(100) < rate) {
                UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.APPLE));
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockPlaceEvent(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        GameRegistry registry = gameService().getRegistry();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        if (!UHCUtils.isAlive(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        Block placedBlock = event.getBlockPlaced();

        if (placedBlock.getType() != Material.FIRE) {
            return;
        }

        if (!registry.isPvpEnabled()) {
            for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                if (entity instanceof Player target) {
                    if (!UHCUtils.isAlive(target.getUniqueId())) {
                        return;
                    }

                    event.setCancelled(true);
                    player.sendRichMessage(
                            "<red>You are not allowed to place or fire in grace period to prevent iPvP.");
                    UHCUtils.sendAlert("<red>" + player.getName() + " try to iPvP " + target.getName() + "!");
                    return;
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBucketEmptyEvent(PlayerBucketEmptyEvent event) {
        Player player = event.getPlayer();
        Material bucket = event.getBucket();
        GameRegistry registry = gameService().getRegistry();
        if (bucket != Material.LAVA_BUCKET) return;

        if (!registry.isPvpEnabled()) {
            for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                if (entity instanceof Player target) {
                    if (!UHCUtils.isAlive(target.getUniqueId())) return;

                    event.setCancelled(true);
                    player.sendRichMessage(
                            "<red>You are not allowed to place lava or fire in grace period to prevent iPvP.");
                    UHCUtils.sendAlert("<red>" + player.getName() + " try to iPvP " + target.getName() + "!");
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        GameRegistry registry = gameService().getRegistry();

        if (!UHCUtils.isAlive(player.getUniqueId()) || !registry.isDamage()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) {
            return;
        }

        if (!UHCUtils.isAlive(damager.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!UHCUtils.isAlive(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        GameRegistry registry = gameService().getRegistry();
        if (!registry.isPvpEnabled()) {
            event.setCancelled(true);
            return;
        }

        if (UHCUtils.isSameTeam(player, damager)) {
            event.setDamage(0);
            return;
        }

        if (event.getCause() == EntityDamageEvent.DamageCause.PROJECTILE
                && player.getHealth() - event.getFinalDamage() > 0.0D
                && event.getDamage() > 0) {
            damager.sendRichMessage(Message.HEALTH
                    .replace("<target>", player.getName())
                    .replace("<health>", String.valueOf(Math.round(player.getHealth()))));
        }
    }

    private static Player resolvePlayerDamager(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    @EventHandler(ignoreCancelled = true)
    public void handleEntityTarget(EntityTargetEvent event) {
        if (event.getTarget() instanceof Player player) {
            if (!UHCUtils.isAlive(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();
        if (Tag.DIAMOND_ORES.isTagged(block.getType())) {
            Profile profile = profileService().getProfile(player.getUniqueId());
            profile.getStats(StatType.DIAMOND_MINED).increase();
        }
    }

    @EventHandler
    public void handlePlayerPortalEvent(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.END_PORTAL) {
            event.setCancelled(true);
            player.sendRichMessage("<red>The end is disabled.");
            return;
        }

        GameService gameService = gameService();
        GameRegistry registry = gameService.getRegistry();
        GameTask gameTask = (GameTask) registry.getGameTask();
        GameSetting setting = gameService.getGame().getSetting();
        String uhcWorld = registry.getUhcWorld();
        String uhcNether = registry.getNetherWorld();
        if (!setting.isNether()) {
            event.setCancelled(true);
            player.sendRichMessage("<red>Nether is currently disabled!");
            return;
        }

        if (!UHCUtils.isAlive(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendRichMessage("<red>You can't access the nether as a spectator.");
            return;
        }

        int netherTime = setting.getNetherTime() * 60;
        if (gameTask != null && gameTask.getSeconds() < netherTime) {
            event.setCancelled(true);
            player.sendRichMessage(
                    "<red>You can't access the nether before " + setting.getNetherTime() + " minute(s).");
            return;
        }

        if (setting.getBorderSize() <= 500) {
            event.setCancelled(true);
            player.sendRichMessage("<red>You can't access the nether after the border shrinks to 500x500.");
            return;
        }

        if (event.getCause() == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL) {
            Location location = event.getFrom();
            int scale = worldService().getNetherScale();
            if (location.getWorld().getEnvironment() == World.Environment.NETHER) {
                location.setWorld(Bukkit.getWorld(uhcWorld));
                location.setX(location.getX() * scale);
                location.setZ(location.getZ() * scale);
            } else {
                location.setWorld(Bukkit.getWorld(uhcNether));
                location.setX(location.getX() / scale);
                location.setZ(location.getZ() / scale);
            }
            event.setTo(location);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerTeleportEvent(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        GameSetting setting = gameService().getGame().getSetting();
        double border = setting.getBorderSize();
        boolean pearlDamage = setting.isPearlDamage();

        if (to == null) return;

        int x = Math.abs(to.getBlockX());
        int z = Math.abs(to.getBlockZ());

        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            if (x > border || z > border) {
                event.setCancelled(true);
                player.getInventory().addItem(ItemStackUtils.of(Material.ENDER_PEARL));
                player.sendRichMessage("<red>You can't pearl outside the border.");
                return;
            }

            if (!pearlDamage) {
                event.setCancelled(true);
                player.teleport(to);
            }

        } else if (!UHCUtils.isAlive(player.getUniqueId()) && !player.hasPermission(Permission.SPECTATE_BYPASS)) {
            if (x > 100 || z > 100) {
                event.setCancelled(true);
                player.teleport(UHCUtils.getCenter());
                player.sendRichMessage("<red>You may only spectate 100x100 blocks!");
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleFoodLevelChangeEvent(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (!UHCUtils.isAlive(player.getUniqueId())) {
                event.setCancelled(true);
                return;
            }

            if (event.getFoodLevel() < player.getFoodLevel() && ThreadLocalRandom.current().nextInt(10) < 8) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBedEnterEvent(PlayerBedEnterEvent event) {
        Player player = event.getPlayer();
        GameSetting setting = gameService().getGame().getSetting();
        if (setting.isBedBomb()) return;

        World world = event.getBed().getLocation().getWorld();
        if (world != null && world.getEnvironment() == World.Environment.NETHER) {
            event.setCancelled(true);
            player.sendRichMessage(Message.BED_BOMB_DISABLED);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleEnterVehicle(VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player player) {
            if (!UHCUtils.isAlive(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }
}
