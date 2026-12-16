package org.hanayori.scilla.config.serializer;

import net.kyori.adventure.text.format.NamedTextColor;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.DeserializationData;
import org.hanayori.aster.config.SerializationData;
import org.hanayori.aster.config.Serializer;

@Service
public class NamedTextColorSerializer implements Serializer<NamedTextColor> {

    @Override
    public Class<NamedTextColor> type() {
        return NamedTextColor.class;
    }

    @Override
    public void serialize(NamedTextColor color, SerializationData data) {
        data.setValue(color.toString());
    }

    @Override
    public NamedTextColor deserialize(DeserializationData data) {
        String input = data.getValue(String.class);
        return input == null ? NamedTextColor.RED : NamedTextColor.NAMES.valueOr(input, NamedTextColor.RED);
    }
}
