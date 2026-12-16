package org.hanayori.scilla.provider.menus.user.recipes;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.aster.util.text.TextUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ItemRecipeMenu extends ScillaPaginatedMenu {

    @Inject
    private ICustomItemRegistry customItemRegistry;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Recipes");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        return new ArrayList<>(customItemRegistry.getCustomItems().values())
                .stream()
                .map(customItem -> MenuItem.of(
                        buildIcon(customItem, player),
                        (clickedPlayer, clickType) -> {
                            playClick(clickedPlayer);
                            new RecipeMenu(customItem).open(player);
                        },
                        false))
                .toList();
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of();
    }

    private ItemStack buildIcon(CustomItem customItem, Player player) {
        ItemStack icon = ItemBuilder.of(customItem.getItem())
                .name("<green>" + customItem.getName())
                .build();

        ItemMeta meta = icon.getItemMeta();
        if (meta == null) return icon;

        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        lore.add(Component.text(" "));
        lore.add(TextUtil.colorize("<gray>Crafted: <green>" + getCraftedAmount(customItem, player) + "/"
                + customItem.getCraftLimit().getAmount()));

        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private int getCraftedAmount(CustomItem customItem, Player player) {
        if (customItem.getCraftLimit().isUnique()) {
            return customItem.getPlayerCrafts().isEmpty() ? 0 : 1;
        }
        return customItem.getPlayerCrafts().getOrDefault(player.getUniqueId(), 0);
    }
}
