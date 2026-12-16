package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

public class GapZapScenario extends Scenario {

    @Override
    public String getName() {
        return "Gap Zap";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLD_NUGGET)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When you take damage while you have regeneration", "<gray>effect the effect will be cancel.")
                .build();
    }

    @EventHandler
    public void handlePlayerDamaged(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (player.hasPotionEffect(PotionEffectType.REGENERATION)) {
            player.removePotionEffect(PotionEffectType.REGENERATION);

            player.sendRichMessage("<red>You have lose your regeneration effect because you taking a damage.");
        }
    }
}
