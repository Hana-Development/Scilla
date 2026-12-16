package org.hanayori.scilla.config.serializer;

import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.DeserializationData;
import org.hanayori.aster.config.SerializationData;
import org.hanayori.aster.config.Serializer;
import org.hanayori.scilla.kit.Kit;

import java.util.Base64;
import java.util.StringJoiner;

@Service
public final class KitSerializer implements Serializer<Kit> {

    @Override
    public Class<Kit> type() {
        return Kit.class;
    }

    @Override
    public void serialize(Kit kit, SerializationData data) {
        data.add("armors", serializeItems(kit.getArmors()));
        data.add("items", serializeItems(kit.getItems()));
    }

    @Override
    public Kit deserialize(DeserializationData data) {
        return new Kit(
                deserializeItems(data.get("armors", String.class)),
                deserializeItems(data.get("items", String.class)));
    }

    private String serializeItems(ItemStack[] input) {
        if (input == null) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("|");
        for (ItemStack item : input) {
            if (item == null || item.getType().isAir()) {
                joiner.add("");
            } else {
                joiner.add(Base64.getEncoder().encodeToString(item.serializeAsBytes()));
            }
        }
        return joiner.toString();
    }

    private ItemStack[] deserializeItems(String output) {
        if (output == null || output.isEmpty()) {
            return new ItemStack[0];
        }
        String[] serializedItems = output.split("\\|", -1);
        ItemStack[] items = new ItemStack[serializedItems.length];
        for (int i = 0; i < serializedItems.length; i++) {
            String encoded = serializedItems[i];
            if (encoded != null && !encoded.isEmpty()) {
                items[i] = ItemStack.deserializeBytes(Base64.getDecoder().decode(encoded));
            }
        }
        return items;
    }
}
