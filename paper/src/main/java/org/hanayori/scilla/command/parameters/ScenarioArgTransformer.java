package org.hanayori.scilla.command.parameters;

import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.hanayori.aster.command.CommandException;
import org.hanayori.aster.command.ParameterType;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.utils.StringUtils;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class ScenarioArgTransformer implements ParameterType<Scenario> {

    private final ScenarioService scenarioService;

    @Override
    public Scenario parse(CommandSender sender, String input) {
        Scenario scenario = scenarioService.getScenario(input);
        if (scenario == null) {
            throw new CommandException("No scenario with the name " + input + " found.");
        }

        return scenario;
    }

    @Override
    public Collection<String> suggest(CommandSender sender) {
        return scenarioService.getScenarios().stream()
                .map(scenario -> StringUtils.rb(scenario.getName()))
                .toList();
    }
}
