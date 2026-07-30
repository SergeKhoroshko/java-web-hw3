package com.example.hw3.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single entry point to the database.
 * <p>
 * The class is a singleton: the connection is opened once, when the instance is
 * created, and every caller reuses it:
 * <pre>{@code
 * Connection conn = Database.getInstance().getConnection();
 * }</pre>
 * <p>
 * Creating the instance also runs the Flyway migrations, so whichever class is
 * started first, the schema and the data are already in place before the first
 * query. That replaces the two services that used to read and execute
 * {@code init_db.sql} and {@code populate_db.sql} by hand.
 * <p>
 * Connection settings come from {@code database.properties} on the classpath.
 * Any of them can be overridden with a system property of the same name, which
 * is how the tests point the application at a throwaway database.
 */
public final class Database {

    private static final String PROPERTIES_FILE = "/database.properties";

    private final String url;
    private final String user;
    private final String password;

    private Connection connection;

    /** Migrates the database and opens the connection, as the task requires. */
    private Database() {
        Properties properties = loadProperties();
        this.url = setting(properties, "db.url", null);
        this.user = setting(properties, "db.user", "");
        this.password = setting(properties, "db.password", "");

        MigrationRunner.migrate(url, user, password);

        this.connection = openConnection();
    }

    /**
     * Initialization-on-demand holder. The class loader guarantees that
     * {@code INSTANCE} is created once and safely published to all threads,
     * without the cost of synchronising every call.
     */
    private static final class Holder {
        private static final Database INSTANCE = new Database();
    }

    public static Database getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * @return the open connection to the database. If the previous connection
     *         was closed, a new one is opened, so the singleton stays usable.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = openConnection();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot check the database connection state", e);
        }
        return connection;
    }

    private Connection openConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot connect to the database at " + url, e);
        }
    }

    /** A system property wins over the value from the properties file. */
    private String setting(Properties properties, String key, String fallback) {
        String value = System.getProperty(key, properties.getProperty(key, fallback));
        if (value == null) {
            throw new IllegalStateException("Setting " + key + " is not defined");
        }
        return value;
    }

    private Properties loadProperties() {
        try (InputStream in = Database.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new IllegalStateException(PROPERTIES_FILE + " not found on the classpath");
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + PROPERTIES_FILE, e);
        }
    }
}
