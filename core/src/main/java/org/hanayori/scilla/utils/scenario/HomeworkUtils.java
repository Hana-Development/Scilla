package org.hanayori.scilla.utils.scenario;

import lombok.RequiredArgsConstructor;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.ScenarioConfig;
import org.hanayori.scilla.utils.RandomSelector;

import java.util.HashSet;
import java.util.Set;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class HomeworkUtils {

    private final ScenarioConfig scenarioConfig;

    private Set<ScenarioConfig.Homework> homeworks;

    public static HomeworkUtils get() {
        return Scilla.getService(HomeworkUtils.class);
    }

    @PostInit
    public void onPostInit() {
        homeworks = new HashSet<>(scenarioConfig.getHomework());
    }

    public ScenarioConfig.Homework getRandomHomework() {
        RandomSelector<ScenarioConfig.Homework> selector = new RandomSelector<>(homeworks);
        return selector.getRandomElement();
    }
}
