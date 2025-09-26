package com.example.gestao.config;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void runScript(DataSource dataSource, Path scriptPath) {
        try {
            String sql = Files.readString(scriptPath);
            executeSql(dataSource, sql);
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler script SQL em " + scriptPath, e);
        }
    }

    private static void executeSql(DataSource dataSource, String rawSql) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            Arrays.stream(rawSql.split(";"))
                    .map(String::trim)
                    .filter(part -> !part.isEmpty())
                    .forEach(part -> executePart(statement, part));
        } catch (SQLException e) {
            throw new IllegalStateException("Erro executando script SQL", e);
        }
    }

    private static void executePart(Statement statement, String sql) {
        try {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Erro executando trecho SQL: " + sql, e);
        }
    }
}
