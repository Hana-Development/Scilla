package org.hanayori.scilla.provider.menus.user;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScenariosMenu extends ScillaMenu {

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
        List<Scenario> scenarios = new ArrayList<>(scenarioService.getEnabledScenarios());
        return Math.clamp((int) Math.ceil((double) scenarios.size() / 9), 1, 6);
    }

    @Override
    public boolean isFilled(Player player) {
        return false;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        List<Scenario> scenarios = scenarioService.getEnabledScenarios();

        if (scenarios.isEmpty()) {
            return Collections.singletonMap(
                    0,
                    MenuItem.of(ItemBuilder.of(Material.REDSTONE_BLOCK)
                            .name("<red>None")
                            .build()));
        }

        Map<Integer, MenuItem> buttons = HashMap.newHashMap(scenarios.size());

        for (int i = 0; i < scenarios.size(); i++) {
            buttons.put(i, MenuItem.of(scenarios.get(i).getIcon()));
        }

        return buttons;
    }
}
