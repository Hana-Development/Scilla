package org.hanayori.scilla.config.impl;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.scilla.utils.Permission;

import java.util.List;
import java.util.Map;

@Getter
@Service
public final class HotBarConfig extends ConfigFile {

    private Map<Integer, HotBarItem> lobby = Map.of(
            0,
            new HotBarItem(
                    null,
                    Material.BOOK,
                    "<aqua>Game Configuration",
                    List.of(" ", "<gray>Right-click to see current", "<gray>game configuration.", " "),
                    "cmd:config"),
            1,
            new HotBarItem(
                    Permission.HOST_PERMISSION,
                    Material.REDSTONE_TORCH,
                    "<aqua>Game Settings",
                    List.of(" ", "<gray>Right-click to settings", "<gray>server configuration.", " "),
                    "cmd:uhc settings"),
            4,
            new HotBarItem(
                    null,
                    Material.NAME_TAG,
                    "<aqua>Stats",
                    List.of(" ", "<gray>Right-click to see", "<gray>your uhc stats.", " "),
                    "cmd:stats"),
            7,
            new HotBarItem(
                    null,
                    Material.EMERALD,
                    "<aqua>Leaderboard",
                    List.of(" ", "<gray>Right-click to see", "<gray>server leaderboards.", " "),
                    "cmd:leaderboards"),
            8,
            new HotBarItem(
                    null,
                    Material.DIAMOND_SWORD,
                    "<aqua>Practice",
                    List.of(
                            " ",
                            "<gray>Right-click to join",
                            "<gray>and practice your skills",
                            "<gray>in practice arena.",
                            " "),
                    "cmd:practice"));

    private Map<Integer, HotBarItem> spectator = Map.of(
            0,
            new HotBarItem(
                    null,
                    Material.COMPASS,
                    "<light_purple>Spectator Compass",
                    List.of(" ", "<gray>Right-click to see", "<gray>all players in game.", " "),
                    "act:alive-players"),
            1,
            new HotBarItem(
                    Permission.HOST_PERMISSION,
                    Material.QUARTZ,
                    "<yellow>Teleport To Random Player",
                    List.of(" ", "<gray>Right-click to teleport", "<gray>to random player in-game.", " "),
                    "act:teleport-random-player"),
            4,
            new HotBarItem(
                    null,
                    Material.WHITE_CARPET,
                    "<white>Better View",
                    List.of(" ", "<gray>Holding this to get better-view.", " "),
                    null),
            5,
            new HotBarItem(
                    null,
                    Material.EMERALD,
                    "<green>Teleport To Center",
                    List.of(" ", "<gray>Right-click to teleport", "<gray>to the center of uhc world.", " "),
                    "act:teleport-center"),
            8,
            new HotBarItem(
                    Permission.HOST_PERMISSION,
                    Material.BOOK,
                    "<aqua>Inspect Player Inventory",
                    List.of(" ", "<gray>Right-click player to", "<gray>inspect inventory.", " "),
                    "act:inspect-inventory"));

    public HotBarConfig() {
        super("hotbar");
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HotBarItem {

        @Comment("Choose the permission for this item. Only the player with this permission will get this item.")
        private String permission;

        @Comment("Material type for this item.")
        private Material material;

        @Comment("Display name for this item.")
        private String name;

        @Comment("Lore for this item.")
        private List<String> lore;

        @Comment("The function when right-click on this item. (cmd:<command>, act:<action>)")
        private String onClick;
    }
}
