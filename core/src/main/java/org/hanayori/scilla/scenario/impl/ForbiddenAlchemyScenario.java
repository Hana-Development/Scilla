package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.config.impl.ScenarioConfig;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class ForbiddenAlchemyScenario extends Scenario {

    @Inject
    private ScenarioConfig scenarioConfig;

    private final int chance;
    private final Map<Material, Integer> brewingDrops;

    public ForbiddenAlchemyScenario() {
        ScenarioConfig.ForbiddenAlchemy config = scenarioConfig.getForbiddenAlchemy();
        chance = config.getChance();
        brewingDrops = config.getIngredients();
    }

    @Override
    public String getName() {
        return "Forbidden Alchemy";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BREWING_STAND)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Mining a Redstone Ore has a chance to drop", "<gray>a brewing ingredient.")
                .build();
    }

    @EventHandler
    public void handleBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (!Tag.REDSTONE_ORES.isTagged(block.getType())) return;

        Random random = ThreadLocalRandom.current();
        int roll = random.nextInt(100);

        if (roll < this.chance) {
            Material drop = getWeightedRandomDrop(random);
            if (drop != null) {
                UHCUtils.dropItem(block.getLocation(), ItemStackUtils.of(drop));
                PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                player.sendRichMessage(
                        Message.FORBIDDEN_ALCHEMY_DROP.replace("<item>", Utilities.getFormattedName(drop.name())));
            }
        }
    }

    private Material getWeightedRandomDrop(Random random) {
        int totalWeight =
                brewingDrops.values().stream().mapToInt(Integer::intValue).sum();
        if (totalWeight <= 0) return null;

        int roll = random.nextInt(totalWeight);
        int cumulative = 0;

        for (Map.Entry<Material, Integer> entry : brewingDrops.entrySet()) {
            cumulative += entry.getValue();
            if (roll < cumulative) {
                return entry.getKey();
            }
        }
        return null;
    }
}
