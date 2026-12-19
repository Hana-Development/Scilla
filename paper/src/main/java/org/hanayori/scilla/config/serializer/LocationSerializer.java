package org.hanayori.scilla.config.serializer;

import org.bukkit.Location;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.DeserializationData;
import org.hanayori.aster.config.SerializationData;
import org.hanayori.aster.config.Serializer;
import org.hanayori.aster.util.position.Position;

@Service
public class LocationSerializer implements Serializer<Location> {

    @Override
    public Class<Location> type() {
        return Location.class;
    }

    @Override
    public void serialize(Location location, SerializationData data) {
        data.setValue(Position.of(location).toString());
    }

    @Override
    public Location deserialize(DeserializationData data) {
        String value = data.getValue(String.class);
        if (value == null) {
            return null;
        }
        return Position.fromString(value).toLocation().orElse(null);
    }
}
