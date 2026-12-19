package org.hanayori.scilla.canvas;

import io.canvasmc.canvas.event.EntityPortalAsyncEvent;
import io.canvasmc.canvas.event.EntityPostPortalAsyncEvent;
import io.canvasmc.canvas.event.EntityPostTeleportAsyncEvent;
import io.canvasmc.canvas.event.EntityTeleportAsyncEvent;
import io.canvasmc.canvas.event.PlayerRespawnAsyncEvent;
import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

import java.util.logging.Level;

/**
 * Canvas replaces the Bukkit teleport, portal, respawn and world change events with its own async ones. This hands them
 * to the plugin's existing handlers as the Bukkit events, so the same handlers work on Paper and Canvas.
 * <p>
 * Only this plugin's handlers are called: other plugins must not receive events the server did not fire.
 */
public final class CanvasEvents implements Listener {

    private final Plugin plugin;
    private final CanvasPortals portals;

    public CanvasEvents(Plugin plugin) {
        this.plugin = plugin;
        this.portals = new CanvasPortals(plugin);
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleport(EntityTeleportAsyncEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerTeleportEvent bukkit =
                new PlayerTeleportEvent(player, event.getFrom().clone(), event.getTo().clone(), event.getCause());
        dispatch(bukkit);
        if (bukkit.isCancelled()) {
            event.setCancelled(true);
        } else if (!bukkit.getTo().equals(event.getTo())) {
            event.setTo(bukkit.getTo());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(EntityPortalAsyncEvent event) {
        Entity entity = event.getEntity();
        Location from = entity.getLocation();
        if (!(entity instanceof Player player)) {
            EntityPortalEvent bukkit = new EntityPortalEvent(entity, from, new Location(event.getTo(), 0, 0, 0));
            dispatch(bukkit);
            event.setCancelled(bukkit.isCancelled());
            return;
        }

        Location nativeTo = new Location(event.getTo(), from.getX(), from.getY(), from.getZ());
        TeleportCause cause =
                event.getPortalType() == PortalType.NETHER ? TeleportCause.NETHER_PORTAL : TeleportCause.END_PORTAL;
        PlayerPortalEvent bukkit = new PlayerPortalEvent(player, from.clone(), nativeTo.clone(), cause);
        dispatch(bukkit);
        if (bukkit.isCancelled()) {
            event.setCancelled(true);
        } else if (!bukkit.getTo().equals(nativeTo)) {
            // Canvas only lets an event pick the target world and always uses the vanilla 1:8 scale.
            event.setCancelled(true);
            portals.teleport(player, bukkit.getTo());
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnAsyncEvent event) {
        PlayerRespawnEvent bukkit = new PlayerRespawnEvent(
                event.getPlayer(),
                event.getRespawnLocation().clone(),
                event.isBedSpawn(),
                event.isAnchorSpawn(),
                event.isMissingRespawnBlock(),
                event.getRespawnReason());
        dispatch(bukkit);
        if (!bukkit.getRespawnLocation().equals(event.getRespawnLocation())) {
            event.setRespawnLocation(bukkit.getRespawnLocation());
        }
    }

    @EventHandler
    public void onPostTeleport(EntityPostTeleportAsyncEvent event) {
        worldChanged(event.getEntity(), event.getFrom().getWorld());
    }

    @EventHandler
    public void onPostPortal(EntityPostPortalAsyncEvent event) {
        worldChanged(event.getEntity(), event.getFrom());
    }

    private void worldChanged(Entity entity, World from) {
        if (entity instanceof Player player && !player.getWorld().equals(from)) {
            dispatch(new PlayerChangedWorldEvent(player, from));
        }
    }

    private void dispatch(Event event) {
        for (RegisteredListener listener : event.getHandlers().getRegisteredListeners()) {
            if (listener.getPlugin() != plugin) continue;
            if (listener.isIgnoringCancelled() && event instanceof Cancellable c && c.isCancelled()) continue;
            try {
                listener.callEvent(event);
            } catch (EventException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not handle " + event.getEventName(), e.getCause());
            }
        }
    }
}
