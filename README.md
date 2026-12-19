# Scilla
Scilla is an open-sourced & powerful UHC plugin that comes with many features.

[![GNU General Public License v3.0](https://img.shields.io/badge/License-GPL_3.0-blue)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25-green)](https://github.com/Hana-Development/Scilla)

## Requirements
- [Paper](https://papermc.io/) 1.21.11 or 26.x+, or [Canvas](https://canvasmc.io/) 26.3+ (Spigot/CraftBukkit and plain Folia not supported)
- [Aster](https://github.com/Hana-Development/Aster)
- [Chunky](https://modrinth.com/plugin/chunky)

Optional
- [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/)
- [LuckPerms](https://luckperms.net/)
- [Apollo](https://lunarclient.dev/)

## Support
Currently, there is no Discord server yet. Open an issue for bug reports!

## Servers using Scilla
- Open a PR to add your server!

## API
Getting the API instance.
```java
@Override
public void onEnable() {
    IScillaAPI api = ScillaAPI.getApi();
}
```
Create a `CustomItem` for the CustomCraft scenario.
```java
public class ExampleItem extends CustomItem {

    @Override
    public String getId() {
        return "example-item";
    }

    @Override
    public String getName() {
        return "Speed Sword";
    }

    @Override
    public ItemStack getItem() {
        // Create an ItemStack for your item.
        return ItemBuilder.of(Material.GOLDEN_SWORD)
                .name("Speed Sword")
                .lore("Killing a player will give you speed!")
                .build();
    }

    @Override
    public CraftLimit getCraftLimit() {
        // This means each player can craft this item only 4 times per game.
        return CraftLimit.of(4);
    }

    @Override
    public List<Recipe> getRecipes() {
        // Always use createResult() as the result, or Scilla won't recognize the craft.
        // Each recipe needs its own fixed key. "plugin" is your plugin instance.
        ShapedRecipe shaped = new ShapedRecipe(new NamespacedKey(plugin, "speed-sword"), createResult());
        shaped.shape(" A ", " A ", " B ");
        shaped.setIngredient('A', Material.SUGAR);
        shaped.setIngredient('B', Material.STICK);

        ShapelessRecipe shapeless =
                new ShapelessRecipe(new NamespacedKey(plugin, "speed-sword-shapeless"), createResult());
        shapeless.addIngredient(2, Material.SUGAR);
        // A Material matches any item of that type. For potions, use an exact choice.
        ItemStack potion = ItemStack.of(Material.POTION);
        potion.editMeta(PotionMeta.class, meta -> meta.setBasePotionType(PotionType.SWIFTNESS));
        shapeless.addIngredient(RecipeChoice.exactChoice(potion));

        return List.of(shaped, shapeless);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Handle giving the killer speed on kill
    }
}
```

Register the `CustomItem`.
```java
@Override
public void onPluginEnable() {
    IScillaAPI api = ScillaAPI.getApi();
    if (api != null) {
        api.registerCustomItem(new ExampleItem());
    }
}
```

## Building
Clone this repository and run:

```bash
./gradlew :paper:clean :paper:shadowJar
```
