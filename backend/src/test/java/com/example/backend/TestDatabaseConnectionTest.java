package com.example.backend;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TestDatabaseConnectionTest {

    @Test
    void テスト用データベースに接続できる() throws SQLException {
        String username = System.getenv("EC_TEST_DB_USERNAME");
        String password = System.getenv("EC_TEST_DB_PASSWORD");

        assertNotNull(username, "テスト用DBのユーザー名が設定されていません");
        assertNotNull(password, "テスト用DBのパスワードが設定されていません");
        assertFalse(username.isBlank(), "テスト用DBのユーザー名が空です");
        assertFalse(password.isBlank(), "テスト用DBのパスワードが空です");

        try (Connection connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/ec_site_test",
                username,
                password
        )) {
            assertEquals("ec_site_test", connection.getCatalog());
        }
    }
}
