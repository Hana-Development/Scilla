package org.hanayori.scilla.config.impl;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.scilla.kit.Kit;

import java.util.Arrays;

@Getter
@Setter
@Service
public final class PracticeConfig extends ConfigFile {

    @Comment("The center location of the practice area.")
    private Location location = new Location(Bukkit.getWorlds().getFirst(), 0, 100, 0);

    @Comment("If true, the practice will be enabled by default.")
    private boolean autoEnable = false;

    @Comment("Choose the maximum players that can join the practice.")
    private int maxPlayers = 50;

    @Comment("Choose the radius to teleport player in the area.")
    private int teleportRadius = 10;

    @Comment("The kit for the player. (Use /practice setkit to set new loadout)")
    private Kit kit = new Kit(
            new ItemStack[] {
                new ItemStack(Material.DIAMOND_HELMET),
                new ItemStack(Material.IRON_CHESTPLATE),
                new ItemStack(Material.IRON_LEGGINGS),
                new ItemStack(Material.DIAMOND_BOOTS)
            },
            Arrays.copyOf(
                    new ItemStack[] {
                        new ItemStack(Material.IRON_SWORD),
                        new ItemStack(Material.BOW),
                        new ItemStack(Material.GOLDEN_APPLE, 3),
                        new ItemStack(Material.ARROW, 4)
                    },
                    36));

    public PracticeConfig() {
        super("practice");
    }
}
