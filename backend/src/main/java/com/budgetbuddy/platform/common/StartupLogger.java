package com.budgetbuddy.platform.common;

import lombok.RequiredArgsConstructor;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class StartupLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

    private final Environment environment;
    private final DataSource dataSource;
    private final ObjectProvider<Flyway> flywayProvider;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String profiles = environment.getActiveProfiles().length > 0
                ? String.join(",", environment.getActiveProfiles())
                : "default";

        String dbInfo = "UNKNOWN";
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            dbInfo = meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion();
        } catch (Exception ex) {
            log.error("Database connection validation failed on startup: {}", ex.getMessage());
        }

        Flyway flyway = flywayProvider.getIfAvailable();
        String flywayStatus = "DISABLED";
        if (flyway != null) {
            int applied = flyway.info().applied().length;
            int pending = flyway.info().pending().length;
            flywayStatus = String.format("ENABLED (applied=%d, pending=%d)", applied, pending);
        }

        log.info("==============================================================");
        log.info("Budget Buddy Backend Started Successfully");
        log.info("Active Spring Profile(s): {}", profiles);
        log.info("Database Engine: {}", dbInfo);
        log.info("Flyway Migration Status: {}", flywayStatus);
        log.info("==============================================================");
    }
}
