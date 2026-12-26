# Kata 6 · Persistence with SQLite

Software Engineering 2 · School of Computer Engineering (ULPGC)

Pablo Campos Rico

## Goal

Show that a good design lets you **replace the data source with a SQLite database without rewriting the application**. The rest of the program works with the entity `Person` and the port `PersonStore`; only the adapter knows about `Connection`, `PreparedStatement` or `ResultSet`.

- **Output port**: `PersonStore` (interface).
- **SQLite adapter**: `SqlitePersonStore`.
- **Second adapter**: `RandomPersonStore` (reads people from the public API randomuser.me).

## Structure

```text
kata6/
├── .gitignore
├── pom.xml
├── db/
│   ├── people.sql                         # Script that creates and fills the table
│   └── people.db                          # SQLite database generated from people.sql
└── src/main/java/software/ulpgc/katas/
    ├── Main.java                          # Opens the store, prints all people and the person with id 3
    ├── architecture/
    │   ├── Person.java                    # Model: record (id, name, birthday)
    │   └── PersonStore.java               # Port: load(id), loadAll(), add(...), Closeable
    └── infraestructure/
        ├── SqlitePersonStore.java         # SQLite adapter
        └── RandomPersonStore.java         # Second adapter (randomuser.me, read only)
```

- **`Person`**: a `record` with `id`, `name` and `birthday` (`Instant`). It does not know anything about the database.
- **`PersonStore`**: the port. It extends `Closeable`, so it can be used in a `try-with-resources` and the connection is always closed.
- **`SqlitePersonStore`**:
    - `createWith(File)` checks that the file exists and throws a `SQLException` if not. Without this check the SQLite driver would silently create an empty database.
    - `load(id)` uses a `PreparedStatement` with `?`, so the parameter is never concatenated into the SQL.
    - `nextPersonIn(ResultSet)` turns each row into a `Person`. The `ResultSet` never leaves the adapter.
    - `add(...)` inserts or updates people (`INSERT ... ON CONFLICT(id) DO UPDATE`).
- **`RandomPersonStore`**: implements the same port with an HTTP call (`HttpClient` + Gson). It is read only: `add` throws an exception.
- **`Main`**: the variable is of type `PersonStore`. To change the storage only the right side of the `=` changes.

## Database

Table `people` (`db/people.sql`):

| Column | Type | Meaning |
|---|---|---|
| `id` | `INTEGER PRIMARY KEY` | Identifier |
| `name` | `TEXT NOT NULL` | Full name |
| `birthday` | `INTEGER NOT NULL` | Birthday as epoch seconds |

The repository includes `people.db` with 5 people. To create it again from the script, delete it and run `people.sql` with any SQLite client (for example, the Database tool of IntelliJ or `sqlite3 db/people.db < db/people.sql`).

## Dependencies

| Dependency | Version | Use |
|---|---|---|
| JDK | 27 | `static void main()` without `String[] args` |
| `org.xerial:sqlite-jdbc` | 3.54.1.0 | SQLite JDBC driver |
| `com.google.code.gson:gson` | 2.15.0 | JSON parsing in `RandomPersonStore` |

## How to run

1. Open the folder in IntelliJ IDEA and load the Maven project (*Load Maven Changes*).
2. Select JDK 27 in *File → Project Structure → Project*.
3. Run `Main`. The working directory must be the project root, because the database path is `db/people.db`.

Expected output:

```text
Person[id=1, name=Ana Garcia, birthday=1990-01-01T00:00:00Z]
Person[id=2, name=Luis Perez, birthday=1992-01-01T00:00:00Z]
Person[id=3, name=Marta Suarez, birthday=1994-01-01T00:00:00Z]
Person[id=4, name=Carlos Ramos, birthday=1996-01-01T00:00:00Z]
Person[id=5, name=Elena Santana, birthday=1998-01-01T00:00:00Z]
id 3 -> Optional[Person[id=3, name=Marta Suarez, birthday=1994-01-01T00:00:00Z]]
```

## Changing the adapter

Only one line of `Main` changes:

```java
try (PersonStore store = SqlitePersonStore.createWith(new File("db/people.db"))) {   // SQLite
try (PersonStore store = new RandomPersonStore(1)) {                                  // randomuser.me
```

The loop that prints the people stays the same.

## Verification

| Check | Expected | Result |
|---|---|---|
| Run `Main` with `db/people.db` | The 5 people and `id 3 -> Optional[...]` | ✅ |

The repository includes everything needed to run it: `pom.xml`, `src` and `db`.

## Video

[Kata 6 video (≤ 7 min)](https://youtu.be/VIDEO_ID)
