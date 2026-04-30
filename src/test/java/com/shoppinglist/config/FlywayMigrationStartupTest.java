package com.shoppinglist.config;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
	"spring.flyway.enabled=true",
	"spring.flyway.init-sqls=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP WITH TIME ZONE"
})
class FlywayMigrationStartupTest {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void runsFlywayMigrationsOnStartup() {
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(*) from shopping_lists", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(*) from shopping_list_items", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(*) from users", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(created_by) from users", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(updated_by) from users", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(created_at) from shopping_lists", Integer.class))
			.doesNotThrowAnyException();
		assertThatCode(() -> jdbcTemplate.queryForObject("select count(updated_at) from shopping_list_items", Integer.class))
			.doesNotThrowAnyException();
	}
}
