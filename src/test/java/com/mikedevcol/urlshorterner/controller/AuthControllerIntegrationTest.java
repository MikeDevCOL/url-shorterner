package com.mikedevcol.urlshorterner.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.repository.RefreshTokenRepository;
import com.mikedevcol.urlshorterner.repository.RoleRepository;
import com.mikedevcol.urlshorterner.repository.UserRepository;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

  @Autowired
  private WebApplicationContext webApplicationContext;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private RoleRepository roleRepository;

  @Autowired
  private RefreshTokenRepository refreshTokenRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    refreshTokenRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  void shouldRegisterUserSuccessfully() throws Exception {

    roleRepository.findByRoleName("ROLE_LIGHT_USER")
        .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_LIGHT_USER")));

    mockMvc.perform(post("/api/v1/auth/sign-up")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "integration@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value("integration@example.com"))
        .andExpect(jsonPath("$.role").value("ROLE_LIGHT_USER"));

    var registeredUsers = userRepository.findAll();

    assertEquals(1, registeredUsers.size());

    var registeredUser = registeredUsers.getFirst();
    assertEquals("integration@example.com", registeredUser.getEmail());
    assertTrue(passwordEncoder.matches("secure-password", registeredUser.getPassword()));
  }

  @Test
  void shouldRejectInvalidRegistrationData() throws Exception {
    mockMvc.perform(post("/api/v1/auth/sign-up")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "invalid-email",
              "password": ""
            }
            """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"));

    assertFalse(userRepository.findAll().stream()
        .anyMatch(user -> "invalid-email".equals(user.getEmail())));
  }

  @Test
  void shouldLoginRegisteredUserAndCreateRefreshCookie() throws Exception {
    roleRepository.findByRoleName("ROLE_LIGHT_USER")
        .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_LIGHT_USER")));

    mockMvc.perform(post("/api/v1/auth/sign-up")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "login@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isCreated());

    MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "login@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isString())
        .andReturn();

    String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);

    assertNotNull(setCookie);
    assertTrue(setCookie.startsWith("refresh_token="));
    assertTrue(setCookie.contains("HttpOnly"));
    assertTrue(setCookie.contains("Secure"));
    assertTrue(setCookie.toLowerCase().contains("samesite=strict"));
    assertTrue(setCookie.contains("Path=/api/v1/auth"));

    var refreshTokens = refreshTokenRepository.findAll();
    assertEquals(1, refreshTokens.size());
    assertTrue(refreshTokens.getFirst().isActive());
    assertEquals("login@example.com", refreshTokens.getFirst().getUser().getEmail());
  }

  @Test
  void shouldRejectLoginWithWrongPassword() throws Exception {
    roleRepository.findByRoleName("ROLE_LIGHT_USER")
        .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_LIGHT_USER")));

    mockMvc.perform(post("/api/v1/auth/sign-up")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "login@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isCreated());

    mockMvc.perform(post("/api/v1/auth/login")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "login@example.com",
              "password": "wrong-password"
            }
            """))
        .andExpect(status().isUnauthorized());

    assertEquals(0, refreshTokenRepository.count());
  }

  @Test
  void shouldRejectLoginWithUnknownEmail() throws Exception {
    mockMvc.perform(post("/api/v1/auth/login")
        .contextPath("/api/v1")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
              "email": "missing@example.com",
              "password": "secure-password"
            }
            """))
        .andExpect(status().isUnauthorized());

    assertEquals(0, refreshTokenRepository.count());
  }
}
