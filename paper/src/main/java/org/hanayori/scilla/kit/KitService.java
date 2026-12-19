package org.hanayori.scilla.kit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.RandomSelector;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class KitService {

    private final MainConfig mainConfig;

    @Getter
    private final Map<Integer, Kit> kits = new ConcurrentHashMap<>();

    @Setter
    private int defaultKit;

    @Getter
    private boolean random;

    private RandomSelector<Integer> randomSelector;

    @PostInit
    public void onPostInit() {
        kits.putAll(mainConfig.getKit().getKits());
        defaultKit = mainConfig.getKit().getDefaultKit();
        random = mainConfig.getKit().isRandomKit();
        randomSelector = new RandomSelector<>(kits.keySet(), ThreadLocalRandom.current());
    }

    @PreDestroy
    public void onPreDestroy() {
        mainConfig.getKit().setKits(kits);
        mainConfig.getKit().setDefaultKit(defaultKit);
        mainConfig.save();
    }

    public @Nullable Kit getKit(int id) {
        return kits.get(id);
    }

    public Kit getDefaultKit() {
        return this.getKit(defaultKit);
    }

    public int findAvailableId(Map<Integer, Kit> kitMap) {
        int id = 0;

        while (kitMap.containsKey(id)) {
            id++;
        }

        return id;
    }

    public Kit getRandomKit() {
        return kits.get(randomSelector.getRandomElement());
    }
}
