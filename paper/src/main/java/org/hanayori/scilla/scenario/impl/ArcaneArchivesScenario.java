package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.concurrent.ThreadLocalRandom;

public class ArcaneArchivesScenario extends Scenario {

    @Override
    public String getName() {
        return "Arcane Archives";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.LAPIS_LAZULI)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Mining a Lapis Lazuli ore have a chance to drop", "<gray>a Book or Exp Bottle.")
                .build();
    }

    @EventHandler
    public void handleBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (!Tag.LAPIS_ORES.isTagged(block.getType())) return;

        int chance = ThreadLocalRandom.current().nextInt(100);
        if (chance < 10) {
            Material material = chance < 5 ? Material.BOOK : Material.EXPERIENCE_BOTTLE;

            PlayerUtils.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
            UHCUtils.dropItem(block.getLocation(), ItemStackUtils.of(material));
            player.sendRichMessage(
                    Message.ARCANE_ARCHIVES_DROP.replace("<item>", Utilities.getFormattedName(material.name())));
        }
    }
}
