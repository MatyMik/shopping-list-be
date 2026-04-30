package com.shoppinglist.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import com.shoppinglist.config.JpaAuditingConfiguration;

@DataJpaTest
@ActiveProfiles("test")
@Import(JpaAuditingConfiguration.class)
@TestPropertySource(properties = {
	"spring.flyway.enabled=true",
	"spring.flyway.init-sqls=CREATE DOMAIN IF NOT EXISTS TIMESTAMPTZ AS TIMESTAMP WITH TIME ZONE"
})
class UserRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	void savesAndLoadsUserByEmail() {
		User user = new User();
		user.setEmail("alice@example.com");
		user.setPasswordHash("hashed-password");

		User saved = userRepository.saveAndFlush(user);
		Optional<User> loaded = userRepository.findByEmail(saved.getEmail());

		assertThat(loaded).isPresent();
		assertThat(loaded.orElseThrow().getId()).isNotNull();
		assertThat(loaded.orElseThrow().getCreatedBy()).isEqualTo("system");
		assertThat(loaded.orElseThrow().getUpdatedBy()).isEqualTo("system");
		assertThat(loaded.orElseThrow().getCreatedAt()).isNotNull();
		assertThat(loaded.orElseThrow().getUpdatedAt()).isNotNull();
	}

	@Test
	void enforcesUniqueEmailConstraint() {
		User first = new User();
		first.setEmail("duplicate@example.com");
		first.setPasswordHash("hash-1");
		userRepository.saveAndFlush(first);

		User duplicate = new User();
		duplicate.setEmail("duplicate@example.com");
		duplicate.setPasswordHash("hash-2");

		assertThatThrownBy(() -> userRepository.saveAndFlush(duplicate))
			.isInstanceOf(DataIntegrityViolationException.class);
	}
}

