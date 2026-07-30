package com.example.hw3.db;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads {@code .sql} files from the {@code sql} directory in the project root
 * and splits a script into separate statements.
 * <p>
 * A naive {@code split(";")} is not enough: a semicolon may appear inside a
 * string literal or inside a comment, and the script would then be cut in the
 * wrong place. The parser below walks the text character by character and keeps
 * track of where it currently is.
 */
public final class SqlScript {

    private static final Path SQL_DIRECTORY = Path.of("sql");

    private SqlScript() {
    }

    /**
     * Reads one file from the {@code sql} directory.
     *
     * @param fileName file name, for example {@code find_max_salary_worker.sql}
     * @return the whole file as a single string
     */
    public static String read(String fileName) {
        Path path = SQL_DIRECTORY.resolve(fileName);
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Cannot read " + path.toAbsolutePath()
                            + ". Run the program with the project root as the working directory.", e);
        }
    }

    /**
     * Reads a file and splits it into executable statements.
     *
     * @return statements in the order they appear, without comments and without
     *         the trailing semicolons; empty statements are dropped
     */
    public static List<String> readStatements(String fileName) {
        return split(read(fileName));
    }

    /** Splits a script into statements, ignoring semicolons inside literals and comments. */
    static List<String> split(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            char next = (i + 1 < script.length()) ? script.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    current.append(c);
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }
            if (!inSingleQuotes && !inDoubleQuotes) {
                if (c == '-' && next == '-') {
                    inLineComment = true;
                    i++;
                    continue;
                }
                if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++;
                    continue;
                }
                if (c == ';') {
                    addIfNotBlank(statements, current);
                    current.setLength(0);
                    continue;
                }
            }
            // A doubled quote inside a literal is an escaped quote, not the end of it.
            if (c == '\'' && !inDoubleQuotes) {
                if (inSingleQuotes && next == '\'') {
                    current.append(c).append(next);
                    i++;
                    continue;
                }
                inSingleQuotes = !inSingleQuotes;
            } else if (c == '"' && !inSingleQuotes) {
                inDoubleQuotes = !inDoubleQuotes;
            }
            current.append(c);
        }
        addIfNotBlank(statements, current);
        return statements;
    }

    private static void addIfNotBlank(List<String> statements, StringBuilder buffer) {
        String statement = buffer.toString().trim();
        if (!statement.isEmpty()) {
            statements.add(statement);
        }
    }
}
