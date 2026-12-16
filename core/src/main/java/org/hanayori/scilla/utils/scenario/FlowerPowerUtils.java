package org.hanayori.scilla.utils.scenario;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.ScenarioConfig;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.RandomSelector;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class FlowerPowerUtils {

    private final GameService gameService;
    private final ScenarioConfig config;

    @Getter
    private Set<ItemStack> items;

    private RandomSelector<ItemStack> selector;

    @Getter
    private int dropXp;

    public static FlowerPowerUtils get() {
        return Scilla.getService(FlowerPowerUtils.class);
    }

    @PostInit
    public void onPostInit() {
        this.items = new HashSet<>();
        this.dropXp = config.getFlowerPower().getExpDrop();
        registerMaterials();
        this.selector = new RandomSelector<>(this.items);
    }

    private void registerMaterials() {
        for (Material material : Material.values()) {
            if (!material.isLegacy() && material.isItem() && !material.isAir()) {
                if (config.getFlowerPower().getBanned().contains(material)) continue;

                items.add(ItemStackUtils.of(material));
            }
        }
    }

    public ItemStack getRandomDrop() {
        ItemStack item = this.selector.getRandomElement();

        if (!gameService.getGame().getSetting().isGodApple() && item.getType() == Material.ENCHANTED_GOLDEN_APPLE) {
            return getRandomDrop();
        }

        Material material = item.getType();
        int maxDrop = Math.min(config.getFlowerPower().getMaxDrop(), material.getMaxStackSize());
        return ItemStackUtils.of(material, ThreadLocalRandom.current().nextInt(maxDrop) + 1);
    }
}
