package org.hanayori.scilla.provider.hotbar;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.item.ItemKey;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.HotBarConfig;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class HotBar implements Listener {

    private static final ItemKey<String> HOTBAR_ID_KEY = ItemKey.ofString("scilla_hotbar_id");

    private final HotBarConfig hotBarConfig;

    private final Map<String, HotBarEntry> entries = new ConcurrentHashMap<>();
    private final Map<String, Integer> lobbyItems = new ConcurrentHashMap<>();

    @PostInit
    public void onPostInit() {
        createItem();
    }

    public void createItem() {
        entries.clear();
        lobbyItems.clear();

        hotBarConfig.getLobby().forEach((slot, item) -> {
            String id = UUID.randomUUID().toString();
            ItemStack stack = ItemBuilder.of(item.getMaterial())
                    .name(item.getName())
                    .lore(item.getLore())
                    .flags(ItemFlag.HIDE_ATTRIBUTES)
                    .tag(HOTBAR_ID_KEY, id)
                    .build();

            entries.put(id, new HotBarEntry(stack, item.getPermission(), item.getOnClick()));
            lobbyItems.put(id, slot);
        });
    }

    public void apply(Player player) {
        player.getInventory().setArmorContents(null);
        player.getInventory().clear();

        lobbyItems.forEach((id, slot) -> {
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
        if (type.equals("cmd") || type.equals("command")) {
            player.performCommand(value);
        }
    }

    private record HotBarEntry(ItemStack item, String permission, String onClick) {}
}
