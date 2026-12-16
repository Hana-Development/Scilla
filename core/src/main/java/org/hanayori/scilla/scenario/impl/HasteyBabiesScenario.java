package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.scenario.Tools;

@IncompatibleWith({HasteyBoysScenario.class, HasteyMenScenario.class})
public class HasteyBabiesScenario extends Scenario {

    @Inject
    private ICustomItemRegistry customItemRegistry;

    @Override
    public String getName() {
        return "Hastey Babies";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLDEN_PICKAXE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every tool that you craft will have Efficiency 1.")
                .build();
    }

    @EventHandler
    public void handlePrepareCraftEvent(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe == null) return;

        ItemStack result = recipe.getResult();
        if (Tools.isTool(result.getType())
                && !customItemRegistry.isCustomItem(result)) {
            event.getInventory()
                    .setResult(ItemBuilder.of(result.getType())
                            .enchant(Enchantment.EFFICIENCY, 1)
                            .build());
        }
    }
}
