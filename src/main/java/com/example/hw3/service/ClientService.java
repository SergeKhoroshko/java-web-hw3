package com.example.hw3.service;

import com.example.hw3.db.Database;
import com.example.hw3.exception.ClientNotFoundException;
import com.example.hw3.exception.DatabaseException;
import com.example.hw3.model.Client;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD operations on the {@code client} table.
 * <p>
 * Every statement is a {@link PreparedStatement}, so a client name is always
 * sent as data and never becomes part of the SQL text.
 * <p>
 * Input is validated before it reaches the database. The rules match the
 * {@code chk_client_name} constraint from the V1 migration, so a bad value is
 * rejected with a clear message instead of a raw SQL error.
 */
public class ClientService {

    /** Shortest allowed client name, same as the CHECK constraint in V1. */
    public static final int MIN_NAME_LENGTH = 2;

    /** Longest allowed client name, same as the CHECK constraint in V1. */
    public static final int MAX_NAME_LENGTH = 1000;

    /**
     * Adds a new client.
     *
     * @param name client name
     * @return identifier of the client that was just created
     * @throws IllegalArgumentException if the name is null, blank, or its length
     *                                  is outside {@value #MIN_NAME_LENGTH}..{@value #MAX_NAME_LENGTH}
     */
    public long create(String name) {
        String validName = validateName(name);

        String sql = "INSERT INTO client (name) VALUES (?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, validName);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("The database returned no identifier for the new client");
                }
                return keys.getLong(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot create client '" + validName + "'", e);
        }
    }

    /**
     * @param id client identifier
     * @return the name of that client
     * @throws IllegalArgumentException  if the identifier is not positive
     * @throws ClientNotFoundException   if no client has this identifier
     */
    public String getById(long id) {
        validateId(id);

        String sql = "SELECT name FROM client WHERE id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new ClientNotFoundException(id);
                }
                return resultSet.getString("name");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read client with id " + id, e);
        }
    }

    /**
     * Gives an existing client a new name.
     *
     * @throws IllegalArgumentException if the identifier or the name is invalid
     * @throws ClientNotFoundException  if no client has this identifier
     */
    public void setName(long id, String name) {
        validateId(id);
        String validName = validateName(name);

        String sql = "UPDATE client SET name = ? WHERE id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, validName);
            statement.setLong(2, id);
            if (statement.executeUpdate() == 0) {
                throw new ClientNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot rename client with id " + id, e);
        }
    }

    /**
     * Deletes a client.
     *
     * @throws IllegalArgumentException if the identifier is not positive
     * @throws ClientNotFoundException  if no client has this identifier
     */
    public void deleteById(long id) {
        validateId(id);

        String sql = "DELETE FROM client WHERE id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new ClientNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Cannot delete client with id " + id
                    + ". A client that still has projects cannot be removed.", e);
        }
    }

    /** @return every client in the table, ordered by identifier */
    public List<Client> listAll() {
        String sql = "SELECT id, name FROM client ORDER BY id";
        try (PreparedStatement statement = connection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            List<Client> clients = new ArrayList<>();
            while (resultSet.next()) {
                clients.add(new Client(resultSet.getLong("id"), resultSet.getString("name")));
            }
            return clients;
        } catch (SQLException e) {
            throw new DatabaseException("Cannot read the list of clients", e);
        }
    }

    // ---------- validation ----------

    /** @return the name with the surrounding whitespace removed */
    private String validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Client name must not be null");
        }
        String trimmed = name.trim();
        if (trimmed.length() < MIN_NAME_LENGTH || trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Client name must be between " + MIN_NAME_LENGTH + " and " + MAX_NAME_LENGTH
                            + " characters, but was " + trimmed.length());
        }
        return trimmed;
    }

    private void validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Client id must be positive, but was " + id);
        }
    }

    private java.sql.Connection connection() {
        return Database.getInstance().getConnection();
    }

    /**
     * Runs every CRUD method once so it is easy to see that they all work.
     */
    public static void main(String[] args) {
        ClientService service = new ClientService();

        System.out.println("clients at start: " + service.listAll().size());

        long id = service.create("Vega Software");
        System.out.println("created id=" + id + ", name=" + service.getById(id));

        service.setName(id, "Vega Software Group");
        System.out.println("renamed to: " + service.getById(id));

        System.out.println("all clients:");
        service.listAll().forEach(client -> System.out.println("   " + client));

        service.deleteById(id);
        System.out.println("deleted id=" + id + ", clients left: " + service.listAll().size());

        try {
            service.create("X");
        } catch (IllegalArgumentException e) {
            System.out.println("validation works: " + e.getMessage());
        }
        try {
            service.getById(999_999);
        } catch (ClientNotFoundException e) {
            System.out.println("missing client handled: " + e.getMessage());
        }
    }
}
