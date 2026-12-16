package org.hanayori.scilla.config.serializer;

import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.DeserializationData;
import org.hanayori.aster.config.SerializationData;
import org.hanayori.aster.config.Serializer;

import java.time.LocalDate;

@Service
public class LocalDateSerializer implements Serializer<LocalDate> {

    @Override
    public Class<LocalDate> type() {
        return LocalDate.class;
    }

    @Override
    public void serialize(LocalDate value, SerializationData data) {
        data.setValue(value.toString());
    }

    @Override
    public LocalDate deserialize(DeserializationData data) {
        String value = data.getValue(String.class);
        return value == null ? LocalDate.now() : LocalDate.parse(value);
    }
}
