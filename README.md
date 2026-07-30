# HW3 — Flyway migrations and CRUD

A Java application for the course *Розробка веб-застосунків на Java*, built on top of the
homework 2 project. The database schema and its test data are now managed by **Flyway
migrations**, and a **ClientService** provides CRUD operations over the `client` table.

## Stack

- Java 21
- Gradle (Groovy DSL)
- H2 2.3.232, embedded file mode
- Flyway 10 (`flyway-core` + `flyway-database-h2`)

## Project layout

```
src/main/resources/db/migration/
  V1__init_db.sql        schema: client, project, worker, project_worker
  V2__populate_db.sql    test data
sql/
  find_*.sql             one SELECT per file, read at runtime by DatabaseQueryService
  print_project_prices.sql
src/main/java/com/example/hw3/
  db/Database.java         singleton: runs the migrations, then holds the Connection
  db/MigrationRunner.java  Flyway configuration and migrate()
  db/SqlScript.java        reads a .sql file and splits it into statements
  model/Client.java        id + name
  model/                   one record per query result
  exception/               ClientNotFoundException, DatabaseException
  service/ClientService.java        CRUD over the client table
  service/DatabaseQueryService.java the reporting queries from homework 2
src/main/resources/
  database.properties      connection settings
```

## Migrations

The two SQL scripts that homework 2 read and executed by hand are now Flyway migrations.
`DatabaseInitService` and `DatabasePopulateService` are gone; nothing in the code loads
`init_db.sql` or `populate_db.sql` any more.

Migrations run automatically when the `Database` singleton is created, so whichever entry point
starts first, the schema and the data are already there. Flyway records what it has applied in
its own `flyway_schema_history` table, so each script runs exactly once.

The log line to look for on the first run:

```
Successfully applied 2 migrations to schema "PUBLIC"
```

On later runs Flyway reports that the schema is already up to date.

To start over, delete the `data/` folder and run again — the database is fully reproducible
from the two migrations.

## ClientService

| Method | Behaviour |
|---|---|
| `long create(String name)` | adds a client, returns the generated id |
| `String getById(long id)` | name of that client |
| `void setName(long id, String name)` | renames the client |
| `void deleteById(long id)` | removes the client |
| `List<Client> listAll()` | every client as `Client(id, name)` |

```java
ClientService service = new ClientService();
long id = service.create("Vega Software");
service.setName(id, "Vega Software Group");
List<Client> all = service.listAll();
service.deleteById(id);
```

### Validation and errors

- A name must not be null and must be 2–1000 characters after trimming; otherwise
  `IllegalArgumentException`. The limits are the same as the `chk_client_name` constraint in V1,
  so bad input is rejected with a readable message instead of a raw SQL error.
- An id must be positive; otherwise `IllegalArgumentException`.
- Reading, renaming or deleting a client that does not exist throws `ClientNotFoundException`.
- A `SQLException` is wrapped in `DatabaseException` with the original cause kept.

## How to run

```bash
./gradlew clientCrud     # runs every CRUD method and prints the results
./gradlew runQueries     # runs the reporting queries from homework 2
```

Both tasks trigger the migrations first. From IntelliJ IDEA, run the `main` method of
`ClientService` or `DatabaseQueryService`; keep the working directory at the project root so the
`sql` folder is found.

## Notes on the implementation

- **Why migrations run from `Database`.** The task asks for the migration engine to replace the
  two loader services. Putting `migrate()` in the singleton's constructor means every entry
  point — a `main`, a test, anything added later — gets an up-to-date database without having to
  remember a setup step.
- **Why the file mode of H2.** Separate runs of the different entry points must see the same
  data; an in-memory database disappears when the JVM exits.
- **`db.url` can be overridden with a system property**, which is how the build points tests at a
  throwaway in-memory database. Settings still live in `database.properties`, not in the code.
- **V2 restarts the identity counters** after inserting rows with explicit ids. Without that, the
  first `create()` would try to reuse id 1 and fail on the primary key.
- **Every statement is a `PreparedStatement`**, so a client name is always bound as data. A name
  containing a quote, such as `O'Brien & Co`, is stored and read back unchanged.
