package org.hanayori.scilla.scenario;

import com.google.common.reflect.ClassPath;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.ConfigType;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.scenario.annotations.Required;
import org.hanayori.scilla.scenario.impl.AbsorptionPartnerScenario;
import org.hanayori.scilla.scenario.impl.BackpacksScenario;
import org.hanayori.scilla.scenario.impl.LoveAtFirstSightScenario;
import org.hanayori.scilla.scenario.impl.RedVsBlueScenario;
import org.hanayori.scilla.scenario.impl.SkyHighScenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.StringUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
public class ScenarioService {

    @Inject
    private TeamService teamService;

    private final List<Scenario> scenarios = new ArrayList<>();
    private final Map<String, Scenario> scenariosByKey = new HashMap<>();
    private final List<String> scenariosToEnable = new ArrayList<>();
    private final List<Scenario> enabledScenarios = new ArrayList<>();

    @Getter
    private final List<ItemStack> droppedItems = new ArrayList<>();

    public void registerScenarios() {
        int loadedCount = 0;

        try {
            ClassPath classPath = ClassPath.from(getClass().getClassLoader());
            for (ClassPath.ClassInfo classInfo : classPath.getTopLevelClasses("org.hanayori.scilla.scenario.impl")) {
                try {
                    Class<?> clazz = classInfo.load();

                    if (!Scenario.class.isAssignableFrom(clazz)
                            || clazz.isInterface()
                            || Modifier.isAbstract(clazz.getModifiers())) {
                        continue;
                    }

                    Scenario scenario =
                            (Scenario) clazz.getDeclaredConstructor().newInstance();

                    if (scenario.shouldRegister()) {
                        scenarios.add(scenario);
                        scenariosByKey.put(normalizeName(scenario.getName()), scenario);
                        loadedCount++;
                    }

                } catch (ReflectiveOperationException e) {
                    log.warn("Failed to instantiate scenario class '{}'.", classInfo.getName(), e);
                } catch (Exception e) {
                    log.warn(
                            "Unexpected error while loading scenario '{}': {}", classInfo.getName(), e.getMessage(), e);
                }
            }

            log.info("Successfully loaded and registered {} scenarios.", loadedCount);
        } catch (Exception e) {
            log.warn("Critical failure while scanning for scenario classes: {}", e.getMessage(), e);
        }
    }

    public void dropScenarioItems(Location location) {
        for (ItemStack item : this.droppedItems) {
            UHCUtils.dropItem(location, item);
        }
    }

    public List<Scenario> getEnabledScenarios() {
        return new ArrayList<>(this.enabledScenarios);
    }

    public List<Scenario> getScenarios() {
        return this.scenarios;
    }

    public List<String> getScenariosToEnable() {
        return this.scenariosToEnable;
    }

    public boolean isEnabled(String name) {
        Scenario scenario = getScenario(name);
        return scenario != null && scenario.isEnabled();
    }

    public Scenario getScenario(String name) {
        if (name == null) {
            return null;
        }
        return scenariosByKey.get(normalizeName(name));
    }

    private String normalizeName(String name) {
        return StringUtils.rb(name).toLowerCase(Locale.ROOT);
    }

    public void toggle(Scenario scenario, GameService gameService, CommandSender sender) {
        if (gameService.getRegistry().getState() == GameState.SCATTERING) {
            sender.sendRichMessage("<red>You cannot edit scenarios while players are being scattered.");
            return;
        }

        if (scenario.isEnabled()) {
            disable(scenario, gameService, sender, true);
        } else {
            enable(scenario, gameService, sender, true);
        }
    }

    public void enable(Scenario scenario, GameService gameService, CommandSender sender, boolean messageLog) {
        if (scenario.getClass().isAnnotationPresent(IncompatibleWith.class)) {
            IncompatibleWith annotation = scenario.getClass().getAnnotation(IncompatibleWith.class);
            Scenario conflict = getTargetScenario(annotation.value(), true);
            if (conflict != null) {
                if (sender != null) {
                    sender.sendRichMessage("<red>You cannot enable " + scenario.getName() + " while "
                            + conflict.getName() + " is active.");
                }
                return;
            }
        }

        if (scenario.getClass().isAnnotationPresent(Required.class)) {
            Required annotation = scenario.getClass().getAnnotation(Required.class);
            Scenario dependency = getTargetScenario(annotation.value(), false);
            if (dependency != null) {
                if (sender != null) {
                    sender.sendRichMessage("<red>" + scenario.getName() + " requires " + dependency.getName()
                            + " to be enabled first.");
                }
                return;
            }
        }

        if (scenario.equals(SkyHighScenario.class)
                && gameService.getGame().getSetting().getBorderSize() <= 500) {
            if (sender != null) {
                sender.sendRichMessage("<red>" + scenario.getName()
                        + " scenario can't enabled while starting border size is lower than 500x500.");
            }
            return;
        }

        if ((scenario.equals(BackpacksScenario.class) || scenario.equals(AbsorptionPartnerScenario.class))
                && gameService.getGame().getSetting().getTeamSize() == 1) {
            if (sender != null) {
                sender.sendRichMessage("<red>" + scenario.getName() + " scenario can only enable in Team game.");
            }
            return;
        }

        if (scenario.equals(RedVsBlueScenario.class) || scenario.equals(LoveAtFirstSightScenario.class)) {
            if (gameService.getRegistry().getState() == GameState.LOBBY) {
                teamService.getTeams().values().forEach(teamService::deleteTeam);
            }
            gameService.getGame().getSetting().setConfig(ConfigType.GAME_TYPE, 2, null);
        }

        if (messageLog) {
            Utilities.broadcast(Message.SCENARIO_ENABLED
                    .replace("<scenario>", scenario.getName())
                    .replace("<player>", (sender instanceof Player) ? sender.getName() : "Console"));
        }

        scenario.setEnabled(true);

        if (!scenariosToEnable.contains(scenario.getName())) {
            scenariosToEnable.add(scenario.getName());
            enabledScenarios.add(scenario);
        }

        if (gameService.getRegistry().getState() == GameState.LOBBY) {
            return;
        }

        droppedItems.addAll(scenario.getDroppedItems());
        Bukkit.getPluginManager().registerEvents(scenario, Scilla.getInstance());

        scenario.onEnable();
    }

    public void disable(Scenario scenario, GameService gameService, CommandSender sender, boolean messageLog) {
        for (Scenario activeScenario : new ArrayList<>(enabledScenarios)) {
            if (activeScenario.equals(scenario)) {
                continue;
            }

            if (activeScenario.getClass().isAnnotationPresent(Required.class)) {
                Required annotation = activeScenario.getClass().getAnnotation(Required.class);

                if (isScenarioInArray(scenario.getClass(), annotation.value())) {
                    disable(activeScenario, gameService, Bukkit.getConsoleSender(), true);
                }
            }
        }

        if (messageLog) {
            Utilities.broadcast(Message.SCENARIO_DISABLED
                    .replace("<scenario>", scenario.getName())
                    .replace("<player>", (sender instanceof Player) ? sender.getName() : "Console"));
        }

        scenario.setEnabled(false);
        scenariosToEnable.remove(scenario.getName());
        enabledScenarios.remove(scenario);

        GameState state = gameService.getRegistry().getState();
        if (state == GameState.LOBBY || state == GameState.SCATTERING) {
            return;
        }

        droppedItems.removeAll(scenario.getDroppedItems());
        HandlerList.unregisterAll(scenario);

        scenario.onDisable();
    }

    private @Nullable Scenario getTargetScenario(Class<? extends Scenario>[] targets, boolean enabled) {
        for (Scenario scenario : scenarios) {
            for (Class<? extends Scenario> targetClass : targets) {
                if (scenario.equals(targetClass) && scenario.isEnabled() == enabled) {
                    return scenario;
                }
            }
        }
        return null;
    }

    private boolean isScenarioInArray(Class<? extends Scenario> target, Class<? extends Scenario>[] array) {
        for (Class<? extends Scenario> clazz : array) {
            if (clazz.equals(target)) {
                return true;
            }
        }
        return false;
    }
}
