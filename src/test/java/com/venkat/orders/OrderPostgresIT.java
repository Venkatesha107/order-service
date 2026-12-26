package com.venkat.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class OrderPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired OrderJpaRepository repository;
    @Autowired DataSeeder seeder;
    @Autowired JdbcTemplate jdbc;

    @Test
    void runsAgainstRealPostgres() {
        String version = jdbc.queryForObject("select version()", String.class);
        assertThat(version).startsWith("PostgreSQL");
    }

    @Test
    void seederIsIdempotent() throws Exception {
        assertThat(repository.count()).isEqualTo(20);   // seeded once at startup
        seeder.run();                                    // run it again, like a restart
        assertThat(repository.count()).isEqualTo(20);   // still 20, no crash
    }
}
