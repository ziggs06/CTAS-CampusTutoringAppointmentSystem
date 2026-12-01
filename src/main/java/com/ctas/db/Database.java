package com.ctas.db;

import com.ctas.exception.DataAccessException;
import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Opens connections and runs units of work. SQLExceptions are translated here, so everything
 * above this class only ever sees DataAccessException (or ValidationException from the service).
 */
public final class Database {

    /** Work that reads or writes using one connection. */
    @FunctionalInterface
    public interface SqlWork<T> { T apply(Connection c) throws SQLException; }

    /** Same, with no result. */
    @FunctionalInterface
    public interface SqlTask { void run(Connection c) throws SQLException; }

    private final String url;
    private final Properties props;

    public Database(Path file) {
        Path abs = file.toAbsolutePath();
        try {
            if (abs.getParent() != null) {
                Files.createDirectories(abs.getParent());
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not create the database folder: " + e.getMessage(), e);
        }
        this.url = "jdbc:sqlite:" + abs;

        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);                                    // off by default in SQLite!
        config.setBusyTimeout(5000);
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);  // take the write lock up front
        this.props = config.toProperties();

        initSchema();
    }

    /** ~/.ctas/ctas.db, or the path given with -Dctas.db=... */
    public static Path defaultPath() {
        String override = System.getProperty("ctas.db");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        return Path.of(System.getProperty("user.home"), ".ctas", "ctas.db");
    }

    public Connection connect() {
        try {
            return DriverManager.getConnection(url, props);
        } catch (SQLException e) {
            throw SqlErrors.translate(e);
        }
    }

    /** Runs read-only work (auto-commit). */
    public <T> T read(SqlWork<T> work) {
        try (Connection c = connect()) {
            return work.apply(c);
        } catch (SQLException e) {
            throw SqlErrors.translate(e);
        }
    }

    /** Runs work atomically: commit on success, rollback on any exception. */
    public <T> T transaction(SqlWork<T> work) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                T result = work.apply(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException ignored) { /* the original error matters more */ }
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(e);
        }
    }

    public void inTransaction(SqlTask task) {
        transaction(c -> { task.run(c); return null; });
    }

    private void initSchema() {
        String script;
        try (InputStream in = Database.class.getResourceAsStream("/db/schema.sql")) {
            if (in == null) {
                throw new DataAccessException("schema.sql is missing from the application", null);
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Could not read schema.sql", e);
        }

        StringBuilder noComments = new StringBuilder();
        for (String line : script.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                noComments.append(line).append('\n');
            }
        }
        inTransaction(c -> {
            try (Statement st = c.createStatement()) {
                for (String sql : noComments.toString().split(";")) {
                    if (!sql.isBlank()) {
                        st.execute(sql);
                    }
                }
            }
        });
    }
}
