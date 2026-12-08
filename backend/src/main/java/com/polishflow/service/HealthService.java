package com.polishflow.service;

import com.polishflow.dto.HealthResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Reports whether the API and its database connection are working.
 */
@Service
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection: Spring passes in the JdbcTemplate it created.
    public HealthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public HealthResponse check() {
        return new HealthResponse("UP", databaseStatus(), Instant.now());
    }

    private String databaseStatus() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return "UP";
        } catch (DataAccessException e) {
            return "DOWN";
        }
    }
}
