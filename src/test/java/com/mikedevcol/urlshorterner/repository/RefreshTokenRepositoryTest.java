package com.mikedevcol.urlshorterner.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDateTime;
import java.util.Set;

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
class RefreshTokenRepositoryTest {

  @Autowired
  EntityManager entityManager;

  @Autowired
  RefreshTokenRepository refreshTokenRepository;

  @Test
  void revokeTokenByTokenValueDeactivatesMatchingToken() {
    persistUserWithToken("refresh-token-2");
    entityManager.flush();
    entityManager.clear();

    int updatedRows = refreshTokenRepository.revokeTokenByTokenValue("refresh-token-2");
    entityManager.clear();

    assertEquals(1, updatedRows);
    assertFalse(refreshTokenRepository.findByToken("refresh-token-2").orElseThrow().isActive());
  }

  @Test
  void revokeTokenByTokenValueReturnsZeroWhenTokenDoesNotExist() {
    assertEquals(0, refreshTokenRepository.revokeTokenByTokenValue("missing-token"));
  }

  @Test
  void revokeTokenByTokenValueReturnsZeroWhenTokenIsAlreadyInactive() {
    persistUserWithToken("inactive-refresh-token");
    entityManager.flush();

    RefreshToken token = refreshTokenRepository.findByToken("inactive-refresh-token").orElseThrow();
    token.setActive(false);
    entityManager.flush();
    entityManager.clear();

    assertEquals(0, refreshTokenRepository.revokeTokenByTokenValue("inactive-refresh-token"));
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

    user.setRefreshTokens(Set.of(token));
    entityManager.flush();
    return user;
  }
}