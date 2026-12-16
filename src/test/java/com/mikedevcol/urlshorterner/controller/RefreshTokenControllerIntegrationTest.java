package com.mikedevcol.urlshorterner.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.repository.RefreshTokenRepository;
import com.mikedevcol.urlshorterner.repository.RoleRepository;
import com.mikedevcol.urlshorterner.repository.UserRepository;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class RefreshTokenControllerIntegrationTest {

  @Autowired
  private WebApplicationContext webApplicationContext;

  @Autowired
  private EntityManager entityManager;

  @Autowired
  private RefreshTokenRepository refreshTokenRepository;

  @Autowired
  private RoleRepository roleRepository;

  @Autowired
  private UserRepository userRepository;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    refreshTokenRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  void shouldReplaceOldRefreshCookieAndPersistNewToken() throws Exception {
    roleRepository.findByRoleName("ROLE_LIGHT_USER")
        .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_LIGHT_USER")));

    mockMvc.perform(post("/api/v1/auth/sign-up")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "refresh-rotation@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isCreated());

    MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "refresh-rotation@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isOk())
        .andReturn();

    String oldCookieHeader = loginResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
    assertNotNull(oldCookieHeader);
    String oldRefreshToken = extractCookieValue(oldCookieHeader);
    String accessToken = extractAccessToken(loginResult.getResponse().getContentAsString());

    var oldTokenEntity = refreshTokenRepository.findByToken(oldRefreshToken).orElseThrow();
    assertTrue(oldTokenEntity.isActive());

    MvcResult rotationResult = mockMvc.perform(post("/api/v1/token/refresh/rotate")
        .contextPath("/api/v1")
        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
        .cookie(new jakarta.servlet.http.Cookie("refresh_token", oldRefreshToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.message").value("Refresh token has been rotated successfully"))
        .andExpect(jsonPath("$.newAccessToken").isString())
        .andReturn();

    String replacementCookieHeader = rotationResult.getResponse().getHeader(HttpHeaders.SET_COOKIE);
    assertNotNull(replacementCookieHeader);
    assertTrue(replacementCookieHeader.startsWith("refresh_token="));
    assertTrue(replacementCookieHeader.contains("HttpOnly"));
    assertTrue(replacementCookieHeader.contains("Secure"));
    assertTrue(replacementCookieHeader.toLowerCase().contains("samesite=strict"));
    assertTrue(replacementCookieHeader.contains("Path=/api/v1/token/refresh"));
    assertTrue(replacementCookieHeader.contains("Max-Age=86400"));

    String newRefreshToken = extractCookieValue(replacementCookieHeader);
    assertNotEquals(oldRefreshToken, newRefreshToken);

    entityManager.clear();
    var persistedOldToken = refreshTokenRepository.findByToken(oldRefreshToken).orElseThrow();
    var persistedNewToken = refreshTokenRepository.findByToken(newRefreshToken).orElseThrow();

    assertFalse(persistedOldToken.isActive());
    assertTrue(persistedNewToken.isActive());
    assertEquals(persistedOldToken.getUser().getId(), persistedNewToken.getUser().getId());
  }

  private String extractCookieValue(String setCookieHeader) {
    return setCookieHeader.substring("refresh_token=".length(), setCookieHeader.indexOf(';'));
  }

  private String extractAccessToken(String responseBody) {
    Matcher matcher = Pattern.compile("\\\"token\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(responseBody);
    assertTrue(matcher.find(), "Login response should contain an access token");
    return matcher.group(1);
  }
}