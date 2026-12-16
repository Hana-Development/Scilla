package org.hanayori.scilla.provider.menus.staff;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;

import java.util.HashMap;
import java.util.Map;

public class WorldEditorMenu extends ScillaMenu {

    @Inject
    private GameService gameService;

    @Inject
    private WorldService worldService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("World Editor");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        buttons.put(
                2,
                MenuItem.of(
                        ItemBuilder.of(Material.GRASS_BLOCK)
                                .name("<dark_green><bold>Create World")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            if (Bukkit.getWorld(gameService.getRegistry().getUhcWorld()) == null) {
                                worldService.createWorld(
                                        gameService.getRegistry().getUhcWorld(),
                                        World.Environment.NORMAL,
                                        WorldType.NORMAL);
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC world does already exist!");
                            }
                        }));

        buttons.put(
                4,
                MenuItem.of(
                        ItemBuilder.of(Material.GRASS_BLOCK)
                                .name("<dark_green><bold>Load World")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            if (Bukkit.getWorld(gameService.getRegistry().getUhcWorld()) != null) {
                                worldService.loadWorld(
                                        gameService.getRegistry().getUhcWorld(),
                                        gameService.getGame().getSetting().getBorderSize());
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC world does not exist!");
                            }
                        }));

        buttons.put(
                6,
                MenuItem.of(
                        ItemBuilder.of(Material.GRASS_BLOCK)
                                .name("<dark_green><bold>Delete World")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            World world =
                                    Bukkit.getWorld(gameService.getRegistry().getUhcWorld());
                            if (world != null) {
                                if (world.getPlayers().isEmpty()) {
                                    worldService.deleteWorld(
                                            gameService.getRegistry().getUhcWorld());
                                } else {
                                    clickedPlayer.sendRichMessage(
                                            "<red>Cannot delete world because there are players on it!");
                                }
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC world does not exist!");
                            }
                        }));

        buttons.put(
                13,
                MenuItem.of(
                        ItemBuilder.of(Material.BEACON)
                                .name("<aqua>Regenerate World")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            GameRegistry registry = gameService.getRegistry();
                            World gameWorld = Bukkit.getWorld(registry.getUhcWorld());
                            World netherWorld = Bukkit.getWorld(registry.getNetherWorld());

                            if (gameWorld != null) {
                                worldService.unloadWorld(gameWorld);
                                worldService.deleteWorld(gameWorld.getName());
                            }

                            if (netherWorld != null) {
                                worldService.unloadWorld(netherWorld);
                                worldService.deleteWorld(netherWorld.getName());
                            }

                            worldService.createWorld(
                                    registry.getUhcWorld(), World.Environment.NORMAL, WorldType.NORMAL);
                            worldService.createWorld(
                                    registry.getNetherWorld(), World.Environment.NETHER, WorldType.NORMAL);

                            clickedPlayer.sendRichMessage(
                                    "<green>Successfully regenerate game world and nether world!");

                            worldService.loadWorld(
                                    registry.getUhcWorld(),
                                    gameService.getGame().getSetting().getBorderSize());
                        }));

        buttons.put(
                20,
                MenuItem.of(
                        ItemBuilder.of(Material.NETHERRACK)
                                .name("<dark_red><bold>Create Nether")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            if (Bukkit.getWorld(gameService.getRegistry().getNetherWorld()) == null) {
                                worldService.createWorld(
                                        gameService.getRegistry().getNetherWorld(),
                                        World.Environment.NETHER,
                                        WorldType.NORMAL);
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC nether does already exist!");
                            }
                        }));

        buttons.put(
                22,
                MenuItem.of(
                        ItemBuilder.of(Material.NETHERRACK)
                                .name("<dark_red><bold>Load Nether")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            if (Bukkit.getWorld(gameService.getRegistry().getNetherWorld()) != null) {
                                worldService.loadWorld(
                                        gameService.getRegistry().getNetherWorld(),
                                        gameService.getGame().getSetting().getBorderSize()
                                                / worldService.getNetherScale());
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC nether does not exist!");
                            }
                        }));

        buttons.put(
                24,
                MenuItem.of(
                        ItemBuilder.of(Material.NETHERRACK)
                                .name("<dark_red><bold>Delete Nether")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            clickedPlayer.closeInventory();

                            World world =
                                    Bukkit.getWorld(gameService.getRegistry().getNetherWorld());
                            if (world != null) {
                                if (world.getPlayers().isEmpty()) {
                                    worldService.deleteWorld(
                                            gameService.getRegistry().getNetherWorld());
                                } else {
                                    clickedPlayer.sendRichMessage(
                                            "<red>Cannot delete nether because there are players on it!");
                                }
                            } else {
                                clickedPlayer.sendRichMessage("<red>The UHC nether does not exist!");
                            }
                        }));

        return buttons;
    }
}
