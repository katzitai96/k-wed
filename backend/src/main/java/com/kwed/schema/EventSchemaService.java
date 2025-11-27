package com.kwed.schema;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class EventSchemaService {
    private final JdbcTemplate jdbcTemplate;

    public EventSchemaService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void createEventSchema(String schemaName) {
        try {
            // Create schema (PostgreSQL syntax)
            jdbcTemplate.execute("CREATE SCHEMA IF NOT EXISTS " + schemaName);
            
            // Set search path to the new schema (PostgreSQL equivalent of USE)
            jdbcTemplate.execute("SET search_path TO " + schemaName + ", public");
            
            // Load and execute DDL
            String ddl = loadEventSchemaDdl();
            String[] statements = ddl.split(";");
            
            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("--")) {
                    jdbcTemplate.execute(trimmed);
                }
            }
            
            // Reset search path to default
            jdbcTemplate.execute("SET search_path TO public");
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to create event schema: " + schemaName, e);
        }
    }

    private String loadEventSchemaDdl() throws IOException {
        ClassPathResource resource = new ClassPathResource("db/migration/event/V1__event_schema.sql");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}

