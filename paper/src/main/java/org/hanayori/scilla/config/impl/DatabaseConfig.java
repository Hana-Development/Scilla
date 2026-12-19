package org.hanayori.scilla.config.impl;

import lombok.Getter;
import lombok.Setter;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.aster.database.StorageType;
import org.hanayori.aster.database.credential.StorageCredentials;

@Getter
@Setter
@Service
public final class DatabaseConfig extends ConfigFile {

    @Comment("Database credentials (MONGODB, MYSQL, MARIADB, POSTGRESQL, SQLITE, H2)")
    private Database database = new Database();

    public DatabaseConfig() {
        super("database");
    }

    public StorageCredentials storageCredentials() {
        return StorageCredentials.builder()
                .type(this.database.type)
                .host(this.database.host)
                .port(this.database.port)
                .database(this.database.database)
                .user(this.database.user)
                .password(this.database.password)
                .uri(this.database.uri)
                .build();
    }

    @Getter
    @Setter
    public static class Database {

        private StorageType type = StorageType.H2;
        private String host = "127.0.0.1";
        private int port = 3306;
        private String database = "scilla";
        private String user = "root";
        private String password = "";
        private String uri = "mongodb://localhost:27017";
    }
}
