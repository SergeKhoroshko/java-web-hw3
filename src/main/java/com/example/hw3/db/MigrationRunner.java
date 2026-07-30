package com.example.hw3.db;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

/**
 * Brings the database schema up to date with Flyway.
 * <p>
 * The migration scripts live in {@code src/main/resources/db/migration} and are
 * named {@code V1__init_db.sql} and {@code V2__populate_db.sql}. Flyway keeps
 * its own table, {@code flyway_schema_history}, so each script is applied
 * exactly once no matter how often the application starts.
 */
final class MigrationRunner {

    private static final String MIGRATIONS_LOCATION = "classpath:db/migration";

    private MigrationRunner() {
    }

    /**
     * Applies every migration that has not been applied yet.
     *
     * @return how many migrations were applied during this call; 0 means the
     *         database was already up to date
     */
    static int migrate(String url, String user, String password) {
        Flyway flyway = Flyway.configure()
                .dataSource(url, user, password)
                .locations(MIGRATIONS_LOCATION)
                .load();

        MigrateResult result = flyway.migrate();

        // targetSchemaVersion is null when Flyway had nothing to do, so the two
        // cases are reported separately instead of printing "version is null".
        if (result.migrationsExecuted == 0) {
            System.out.println("Flyway: the database is already up to date, no migrations applied");
        } else {
            System.out.println("Flyway: applied " + result.migrationsExecuted
                    + " migration(s), schema is now at version " + result.targetSchemaVersion);
        }
        return result.migrationsExecuted;
    }
}
