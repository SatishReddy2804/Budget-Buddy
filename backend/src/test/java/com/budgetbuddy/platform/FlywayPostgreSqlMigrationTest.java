package com.budgetbuddy.platform;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class FlywayPostgreSqlMigrationTest {

    @Test
    @DisplayName("Should execute V1, V2, and V3 Flyway migrations cleanly in PostgreSQL compatibility mode")
    void shouldExecuteAllFlywayMigrationsCleanly() throws Exception {
        String url = "jdbc:h2:mem:flyway_pg_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;NON_KEYWORDS=MONTH,YEAR";

        Flyway flyway = Flyway.configure()
                .dataSource(url, "sa", "")
                .locations("classpath:db/migration")
                .load();

        MigrateResult result = flyway.migrate();
        assertTrue(result.success);
        assertEquals(3, result.migrationsExecuted);

        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             Statement stmt = conn.createStatement()) {

            try (ResultSet rsCat = stmt.executeQuery("SELECT COUNT(*) FROM expense_categories")) {
                assertTrue(rsCat.next());
                assertEquals(11, rsCat.getInt(1));
            }

            try (ResultSet rsOpp = stmt.executeQuery("SELECT COUNT(*) FROM opportunities")) {
                assertTrue(rsOpp.next());
                assertEquals(13, rsOpp.getInt(1));
            }
        }
    }
}
