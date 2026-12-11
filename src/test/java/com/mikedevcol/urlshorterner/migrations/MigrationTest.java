package com.mikedevcol.urlshorterner.migrations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import com.mikedevcol.urlshorterner.config.PostgresTestConfiguration;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class MigrationTest {

  @Autowired
  JdbcTemplate jdbcTemplate;

  @Test
  void shouldCreateUsersTable() {
    Integer count = jdbcTemplate.queryForObject(
        """
            SELECT COUNT(*)
            FROM information_schema.tables
            WHERE table_schema = 'public'
            AND table_name = 'users'
            """,
        Integer.class);

    assertEquals(1, count);
  }

  @Test
  void shouldCreateRolesTable() {

    Integer count = jdbcTemplate.queryForObject(
        """
            SELECT COUNT(*)
            FROM information_schema.tables
            WHERE table_schema = 'public'
            AND table_name = 'roles'
            """,
        Integer.class);

    assertEquals(1, count);

  }
}
