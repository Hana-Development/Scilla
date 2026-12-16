package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.api.event.ScillaMinuteEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.config.impl.ScenarioConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.scenario.HomeworkUtils;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class HomeworkScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Inject
    private HomeworkUtils homeworkUtils;

    private final MetaKey<Material> HOMEWORK_ITEM_KEY =
            MetaKey.create("scilla:homework-item-key", Material.class);
    private final MetaKey<Integer> HOMEWORK_AMOUNT_KEY = MetaKey.createIntegerKey("scilla:homework-amount-key");

    @Override
    public String getName() {
        return "Homework";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.WRITABLE_BOOK)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Every 10 minutes player will get assigned item",
                        "<gray>you much collect and have it in inventory.",
                        "<gray>If you do not have the item you will lose 1 full heart.",
                        "<gray>If you have it you will gain 1 full heart.")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();
        handleHomework(player);
    }

    @EventHandler
    public void handleMinute(ScillaMinuteEvent event) {
        int minutes = event.getMinutes();

        if (minutes % 10 == 0) {
            for (UUID uuid : gameService.getRegistry().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    handleHomework(player);
                }
            }
        }
    }

    private void handleHomework(Player player) {
        Material previous = Metadata.provideForPlayer(player).getOrNull(HOMEWORK_ITEM_KEY);
        if (previous != null) {
            int amount = Metadata.provideForPlayer(player).getOrDefault(HOMEWORK_AMOUNT_KEY, 1);

            if (player.getInventory().containsAtLeast(new ItemStack(previous), amount)) {
                PlayerUtils.setMaxHealth(player, PlayerUtils.getMaxHealth(player) + 2);
                player.sendRichMessage("<#607B89><bold>YOU DID THE HOMEWORK! <green><bold>YOU GAIN 1 MORE HEART.");
            } else {
                PlayerUtils.setMaxHealth(player, Math.max(2, PlayerUtils.getMaxHealth(player) - 2));
                player.sendRichMessage("<#607B89><bold>YOU DIDN'T DO THE HOMEWORK. <red><bold>YOU LOSE 1 HEART.");
            }
        }

        ScenarioConfig.Homework homework = homeworkUtils.getRandomHomework();

        Material material = homework.getMaterial();
        Metadata.provideForPlayer(player).put(HOMEWORK_ITEM_KEY, material);

        int amount = ThreadLocalRandom.current().nextInt(homework.getMinAmount(), homework.getMaxAmount());
        Metadata.provideForPlayer(player).put(HOMEWORK_AMOUNT_KEY, amount);

        player.sendRichMessage(Message.CHAT_BAR);
        player.sendRichMessage("<#74D2ED><bold>The homework has been assigned!");
        player.sendRichMessage(" ");
        player.sendRichMessage("<gray>- <green>" + amount + "x " + Utilities.getFormattedName(material.name()));
        player.sendRichMessage(Message.CHAT_BAR);
        PlayerUtils.playSound(player, Sound.ENTITY_PLAYER_LEVELUP);
    }
}
