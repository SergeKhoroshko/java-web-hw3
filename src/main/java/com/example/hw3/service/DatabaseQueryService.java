package com.example.hw3.service;

import com.example.hw3.db.Database;
import com.example.hw3.db.SqlScript;
import com.example.hw3.model.ClientProject;
import com.example.hw3.model.LongestProject;
import com.example.hw3.model.MaxProjectCountClient;
import com.example.hw3.model.MaxSalaryWorker;
import com.example.hw3.model.ProjectPrice;
import com.example.hw3.model.WorkerByLevel;
import com.example.hw3.model.YoungestEldestWorker;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the SELECT queries stored in the {@code sql} directory and turns the
 * rows into Java objects.
 * <p>
 * There is one method per {@code .sql} file. Every query goes through a
 * {@link PreparedStatement}: the two queries that take parameters need it for
 * safety, and using the same path for the rest keeps the code uniform.
 */
public class DatabaseQueryService {

    /** Maps the current row of a {@link ResultSet} to an object. */
    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet resultSet) throws SQLException;
    }

    // ---------- queries without parameters ----------

    /** @return the client (or clients) with the largest number of projects */
    public List<MaxProjectCountClient> findMaxProjectsClient() {
        return query("find_max_projects_client.sql",
                rs -> new MaxProjectCountClient(rs.getString("name"), rs.getInt("project_count")));
    }

    /** @return the longest project, with its duration in months */
    public List<LongestProject> findLongestProject() {
        return query("find_longest_project.sql",
                rs -> new LongestProject(rs.getString("name"), rs.getInt("month_count")));
    }

    /** @return the worker (or workers) with the highest salary */
    public List<MaxSalaryWorker> findMaxSalaryWorker() {
        return query("find_max_salary_worker.sql",
                rs -> new MaxSalaryWorker(rs.getString("name"), rs.getInt("salary")));
    }

    /** @return the youngest and the eldest workers */
    public List<YoungestEldestWorker> findYoungestEldestWorkers() {
        return query("find_youngest_eldest_workers.sql",
                rs -> new YoungestEldestWorker(
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getObject("birthday", LocalDate.class)));
    }

    /** @return every project with its price */
    public List<ProjectPrice> printProjectPrices() {
        return query("print_project_prices.sql",
                rs -> new ProjectPrice(rs.getString("name"), rs.getLong("price")));
    }

    // ---------- queries with parameters ----------

    /**
     * @param clientName exact client name
     * @return the projects ordered by that client
     */
    public List<ClientProject> findProjectsByClient(String clientName) {
        return query("find_projects_by_client.sql",
                rs -> new ClientProject(
                        rs.getString("name"),
                        rs.getObject("start_date", LocalDate.class),
                        rs.getObject("finish_date", LocalDate.class)),
                clientName);
    }

    /**
     * @param level     worker level: Trainee, Junior, Middle or Senior
     * @param minSalary lowest salary to include
     * @return the matching workers, highest salary first
     */
    public List<WorkerByLevel> findWorkersByLevelAndMinSalary(String level, int minSalary) {
        return query("find_workers_by_level_and_min_salary.sql",
                rs -> new WorkerByLevel(
                        rs.getString("name"),
                        rs.getString("level"),
                        rs.getInt("salary")),
                level, minSalary);
    }

    // ---------- shared plumbing ----------

    /**
     * Reads the file, runs it as a prepared statement and maps every row.
     *
     * @param fileName name of the file inside the {@code sql} directory
     * @param mapper   turns one row into an object
     * @param params   values for the {@code ?} placeholders, in order
     */
    private <T> List<T> query(String fileName, RowMapper<T> mapper, Object... params) {
        String sql = singleStatement(fileName);

        try (PreparedStatement statement = Database.getInstance().getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (resultSet.next()) {
                    rows.add(mapper.map(resultSet));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot run the query from " + fileName, e);
        }
    }

    /** Each query file must hold exactly one statement. */
    private String singleStatement(String fileName) {
        List<String> statements = SqlScript.readStatements(fileName);
        if (statements.size() != 1) {
            throw new IllegalStateException(
                    fileName + " must contain exactly one statement, found " + statements.size());
        }
        return statements.get(0);
    }

    /**
     * Runs every query method once and prints the results, so it is easy to see
     * that all of them work and that nothing throws.
     */
    public static void main(String[] args) {
        DatabaseQueryService service = new DatabaseQueryService();

        print("Client with the most projects", service.findMaxProjectsClient());
        print("Longest project", service.findLongestProject());
        print("Worker with the highest salary", service.findMaxSalaryWorker());
        print("Youngest and eldest workers", service.findYoungestEldestWorkers());
        print("Project prices", service.printProjectPrices());
        print("Projects of Nordwind Logistics", service.findProjectsByClient("Nordwind Logistics"));
        print("Senior workers with salary >= 9000", service.findWorkersByLevelAndMinSalary("Senior", 9000));
    }

    private static void print(String title, List<?> rows) {
        System.out.println();
        System.out.println("== " + title + " (" + rows.size() + ") ==");
        rows.forEach(row -> System.out.println("   " + row));
    }
}
