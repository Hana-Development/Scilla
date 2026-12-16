package org.hanayori.scilla.listener;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.utils.GoldenHead;

// Golden/player heads are consumable via Paper's CONSUMABLE component; stop them being placed.
@Service
public class ConsumableItemListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (GoldenHead.isGoldenHead(item) || item.getType() == Material.PLAYER_HEAD) {
            event.setCancelled(true);
        }
    }
}
