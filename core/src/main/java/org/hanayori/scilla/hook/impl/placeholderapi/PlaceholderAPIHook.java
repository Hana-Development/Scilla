package org.hanayori.scilla.hook.impl.placeholderapi;

import lombok.extern.slf4j.Slf4j;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;
import org.hanayori.scilla.hook.PluginHook;

@Slf4j
public class PlaceholderAPIHook implements PluginHook, PlaceholderAPISupport {

    @Override
    public void register() {
        new ScillaPlaceholderAPIExpansion().register();

        log.info("Hooked 'PlaceholderAPI' for Placeholder support.");
    }

    @Override
    public String replace(Player player, String message) {
        return PlaceholderAPI.setPlaceholders(player, message);
    }
}
