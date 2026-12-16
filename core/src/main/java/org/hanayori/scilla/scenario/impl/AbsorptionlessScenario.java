package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

@IncompatibleWith(AbsorptionPartnerScenario.class)
public class AbsorptionlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Absorptionless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLDEN_APPLE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot get Absorption effect.")
                .build();
    }

    @EventHandler
    public void handlePlayerConsumeEvent(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        if (player.hasPotionEffect(PotionEffectType.ABSORPTION)) {
            player.removePotionEffect(PotionEffectType.ABSORPTION);
        }
    }
}
