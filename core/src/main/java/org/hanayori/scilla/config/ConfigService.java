package org.hanayori.scilla.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.scilla.config.impl.HotBarConfig;
import org.hanayori.scilla.config.impl.LeaderboardConfig;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;
import org.hanayori.scilla.config.impl.PracticeConfig;
import org.hanayori.scilla.config.impl.ScenarioConfig;
import org.hanayori.scilla.config.impl.ScoreboardConfig;
import org.hanayori.scilla.config.impl.DatabaseConfig;
import org.hanayori.scilla.config.impl.UHCConfig;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.hanayori.scilla.utils.Message;

import java.util.List;

@Getter
@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigService {

    private final HotBarConfig hotBarConfig;
    private final LeaderboardConfig leaderboardConfig;
    private final MainConfig mainConfig;
    private final MessageConfig messageConfig;
    private final PracticeConfig practiceConfig;
    private final ScenarioConfig scenarioConfig;
    private final ScoreboardConfig scoreboardConfig;
    private final DatabaseConfig databaseConfig;
    private final UHCConfig uhcConfig;
    private final WorldConfig worldConfig;

    @PostInit
    public void onPostInit() {
        Message.init(messageConfig, mainConfig);
        log.info("Loaded {} configurations.", all().size());
    }

    @PreDestroy
    public void onPreDestroy() {
        saveAll();
    }

    public List<ConfigFile> all() {
        return List.of(
                hotBarConfig,
                leaderboardConfig,
                mainConfig,
                messageConfig,
                practiceConfig,
                scenarioConfig,
                scoreboardConfig,
                databaseConfig,
                uhcConfig,
                worldConfig);
    }

    public void loadAll() {
        all().forEach(ConfigFile::load);
        Message.init(messageConfig, mainConfig);
    }

    public void saveAll() {
        all().forEach(ConfigFile::save);
    }
}
