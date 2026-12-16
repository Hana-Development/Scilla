package org.hanayori.scilla.provider.hotbar;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.item.ItemKey;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.HotBarConfig;
import org.hanayori.scilla.provider.menus.staff.InspectMenu;
import org.hanayori.scilla.provider.menus.user.AlivePlayersMenu;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class HotBar implements Listener {

    private static final ItemKey<String> HOTBAR_ID_KEY = ItemKey.ofString("scilla_hotbar_id");

    private final GameService gameService;
    private final HotBarConfig hotBarConfig;

    private final Map<String, HotBarEntry> entries = new ConcurrentHashMap<>();
    private final Map<String, Integer> lobbyItems = new ConcurrentHashMap<>();
    private final Map<String, Integer> spectatorItems = new ConcurrentHashMap<>();

    public static HotBar get() {
        return Scilla.getService(HotBar.class);
    }

    @PostInit
    public void onPostInit() {
        createItem();
    }

    public void createItem() {
        entries.clear();
        lobbyItems.clear();
        spectatorItems.clear();

        BiConsumer<Map<String, Integer>, Map<Integer, HotBarConfig.HotBarItem>> createItems =
                (itemsMap, itemsConfig) -> itemsConfig.forEach((slot, item) -> {
                    String id = UUID.randomUUID().toString();
                    ItemStack stack = ItemBuilder.of(item.getMaterial())
                            .name(item.getName())
                            .lore(item.getLore())
                            .flags(ItemFlag.HIDE_ATTRIBUTES)
                            .tag(HOTBAR_ID_KEY, id)
                            .build();

                    entries.put(id, new HotBarEntry(stack, item.getPermission(), item.getOnClick()));
                    itemsMap.put(id, slot);
                });

        createItems.accept(lobbyItems, hotBarConfig.getLobby());
        createItems.accept(spectatorItems, hotBarConfig.getSpectator());
    }

    public void apply(Player player) {
        player.getInventory().setArmorContents(null);
        player.getInventory().clear();

        Map<String, Integer> itemsToApply = !UHCUtils.isAlive(player.getUniqueId()) ? spectatorItems : lobbyItems;
        itemsToApply.forEach((id, slot) -> {
            HotBarEntry entry = entries.get(id);
            if (entry == null) {
                return;
            }
            if (entry.permission() != null && !entry.permission().isEmpty() && !player.hasPermission(entry.permission())) {
                return;
            }
            player.getInventory().setItem(slot, entry.item().clone());
        });
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || !HOTBAR_ID_KEY.has(item)) {
            return;
        }
        HotBarEntry entry = entries.get(HOTBAR_ID_KEY.get(item));
        if (entry == null || entry.onClick() == null || entry.onClick().isEmpty()) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();
        String[] parts = entry.onClick().split(":", 2);
        if (parts.length != 2) {
            return;
        }

        String type = parts[0].toLowerCase();
        String value = parts[1];
        switch (type) {
            case "cmd", "command" -> player.performCommand(value);
            case "act", "action" -> {
                switch (value.toLowerCase()) {
                    case "alive-players" -> new AlivePlayersMenu().open(player);
                    case "teleport-center" -> player.teleport(UHCUtils.getCenter());
                    case "teleport-random-player" -> {
                        Player randomPlayer = getRandomPlayer();
                        if (randomPlayer != null) {
                            player.teleport(randomPlayer);
                        } else {
                            player.sendRichMessage("<red>Teleporting to a random player has failed...");
                        }
                    }
                    default -> {}
                }
            }
            default -> {}
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = PlayerUtils.getItemInHand(player);
        if (item == null || !HOTBAR_ID_KEY.has(item)) {
            return;
        }
        HotBarEntry entry = entries.get(HOTBAR_ID_KEY.get(item));
        if (entry == null || entry.onClick() == null || entry.onClick().isEmpty()) {
            return;
        }
        String[] parts = entry.onClick().split(":", 2);
        if (parts.length != 2) {
            return;
        }
        String type = parts[0].toLowerCase();
        String value = parts[1];
        if ((type.equals("act") || type.equals("action")) && value.equalsIgnoreCase("inspect-inventory")) {
            Entity entity = event.getRightClicked();
            if (entity instanceof Player clickedPlayer) {
                event.setCancelled(true);
                new InspectMenu(clickedPlayer).open(player);
            }
        }
    }

    private Player getRandomPlayer() {
        List<UUID> players = gameService.getRegistry().getAlivePlayers();
        if (players.isEmpty()) {
            return null;
        }

        for (int i = 0; i < players.size() * 2; i++) {
            int index = ThreadLocalRandom.current().nextInt(players.size());
            Player candidate = Bukkit.getPlayer(players.get(index));
            if (candidate != null) {
                return candidate;
            }
        }
        return null;
    }

    private record HotBarEntry(ItemStack item, String permission, String onClick) {}
}
