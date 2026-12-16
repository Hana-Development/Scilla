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

@IncompatibleWith({HasteyBabiesScenario.class, HasteyMenScenario.class})
public class HasteyBoysScenario extends Scenario {

    @Inject
    private ICustomItemRegistry customItemRegistry;

    @Override
    public String getName() {
        return "Hastey Boys";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.STONE_PICKAXE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every tool that you craft will have", "<gray>Efficiency 3 and Unbreaking 1.")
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
                            .enchant(Enchantment.EFFICIENCY, 3)
                            .enchant(Enchantment.UNBREAKING, 1)
                            .build());
        }
    }
}
