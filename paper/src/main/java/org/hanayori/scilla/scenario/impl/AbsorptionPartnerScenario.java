package org.hanayori.scilla.scenario.impl;

import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.utils.Message;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.UUID;

@IncompatibleWith(AbsorptionlessScenario.class)
public class AbsorptionPartnerScenario extends Scenario {

    @Override
    public String getName() {
        return "Absorption Partner";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLDEN_CARROT)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Whenever you eat a golden apple or golden head,",
                        "<gray>your teammate will gain an absorption heart.")
                .build();
    }

    @EventHandler
    public void handlePlayerItemConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.getType() == Material.GOLDEN_APPLE || GoldenHead.isGoldenHead(item)) {
            Player player = event.getPlayer();
            Team team = UHCUtils.getTeam(player);
            if (team != null) {
                for (UUID uuid : team.getMembers(true)) {
                    Player member = Bukkit.getPlayer(uuid);
                    if (member != null) {
                        Schedulers.getEntityScheduler(member).execute(() -> member.addPotionEffect(
                                new PotionEffect(PotionEffectType.ABSORPTION, 3000, 0)));
                        member.sendRichMessage(
                                Message.ABSORPTION_PARTNER_RECEIVED.replace("<player>", player.getName()));
                    }
                }
            }
        }
    }
}
