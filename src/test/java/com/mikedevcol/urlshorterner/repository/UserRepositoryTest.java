package com.mikedevcol.urlshorterner.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.mikedevcol.urlshorterner.models.RefreshToken;
import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.models.User;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

  @Autowired
  EntityManager entityManager;

  @Autowired
  UserRepository userRepository;

  @Test
  void findByTokenReturnsUserAssociatedWithToken() {
    User expectedUser = persistUserWithToken("refresh-token-1");

    var result = userRepository.findByToken("refresh-token-1");

    assertTrue(result.isPresent());
    assertEquals(expectedUser.getId(), result.get().getId());
  }

  @Test
  void findByTokenReturnsEmptyWhenTokenDoesNotExist() {
    assertTrue(userRepository.findByToken("missing-token").isEmpty());
  }

  private User persistUserWithToken(String tokenValue) {
    Role role = new Role();
    role.setRoleName("ROLE_USER");
    entityManager.persist(role);

    User user = new User();
    user.setEmail("user@example.com");
    user.setPassword("encoded-password");
    user.setRole(role);
    entityManager.persist(user);

    LocalDateTime issuedAt = LocalDateTime.now();
    RefreshToken token = new RefreshToken();
    token.setToken(tokenValue);
    token.setActive(true);
    token.setUser(user);
    token.setIssuedAt(issuedAt);
    token.setExpiresAt(issuedAt.plusDays(1));
    entityManager.persist(token);
    entityManager.flush();

    return user;
  }
}