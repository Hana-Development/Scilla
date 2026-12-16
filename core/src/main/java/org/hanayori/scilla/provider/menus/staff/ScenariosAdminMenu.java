package org.hanayori.scilla.provider.menus.staff;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.utils.Permission;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScenariosAdminMenu extends ScillaPaginatedMenu {

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Scenarios");
    }

    @Override
    public int getRows(Player player) {
        return 6;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        for (Scenario scenario : scenarioService.getScenarios()) {
            buttons.add(MenuItem.of(buildScenarioItem(scenario), (clickedPlayer, clickType) -> {
                if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;

                toggleScenario(scenario, clickedPlayer);
                playClick(clickedPlayer);
                open(clickedPlayer, view.page());
            }));
        }

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of();
    }

    private void toggleScenario(Scenario scenario, Player player) {
        if (scenario.isEnabled()) {
            scenarioService.disable(scenario, gameService, player, true);
        } else {
            scenarioService.enable(scenario, gameService, player, true);
        }
    }

    private ItemStack buildScenarioItem(Scenario scenario) {
        ItemBuilder item = ItemBuilder.of(scenario.getIcon());

        item.name("<#74D2ED>" + scenario.getName());
        item.lore(getToggleLore(scenario.isEnabled()));

        return item.build();
    }

    private List<String> getToggleLore(boolean enabled) {
        return enabled
                ? List.of(" ", "<yellow>» <green>Enabled", "<red>  Disabled", " ")
                : List.of(" ", "<green>  Enabled", "<yellow>» <red>Disabled", " ");
    }
}
