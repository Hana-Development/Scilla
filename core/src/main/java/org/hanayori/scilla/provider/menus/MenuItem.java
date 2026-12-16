package org.hanayori.scilla.provider.menus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.hanayori.aster.menu.Button;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.utils.scenario.Tools;

import java.util.function.BiConsumer;

@Getter
@Setter
@AllArgsConstructor
public class MenuItem {

    private ItemStack item;
    private BiConsumer<Player, ClickType> callback;
    private boolean hideAttributes;

    public MenuItem(ItemStack item, boolean hideAttributes) {
        this(item, null, hideAttributes);
    }

    public static MenuItem of(ItemStack item) {
        return new MenuItem(item, true);
    }

    public static MenuItem of(ItemStack item, boolean hideAttributes) {
        return new MenuItem(item, hideAttributes);
    }

    public static MenuItem of(ItemStack item, BiConsumer<Player, ClickType> callback) {
        return new MenuItem(item, callback, true);
    }

    public static MenuItem of(ItemStack item, BiConsumer<Player, ClickType> callback, boolean hideAttributes) {
        return new MenuItem(item, callback, hideAttributes);
    }

    public Button build() {
        ItemStack built = item.clone();
        ItemMeta meta = built.getItemMeta();
        if (meta != null) {
            if (hideAttributes) {
                if (Tools.isArmor(built.getType()) || Tools.isTool(built.getType(), true)) {
                    handleItemAttribute(meta);
                }
                meta.addItemFlags(ItemFlag.values());
            }
            if (meta instanceof Damageable damageable && built.getType().getMaxDurability() > 0) {
                damageable.setDamage(0);
            }
            built.setItemMeta(meta);
        }

        if (callback == null) {
            return Button.of(built);
        }
        return Button.of(built, click -> callback.accept(click.player(), click.type()));
    }

    private void handleItemAttribute(ItemMeta meta) {
        NamespacedKey key = new NamespacedKey(Scilla.getInstance(), "menu-attack-damage");
        meta.addAttributeModifier(
                Attribute.ATTACK_DAMAGE,
                new AttributeModifier(key, 10, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
    }
}
