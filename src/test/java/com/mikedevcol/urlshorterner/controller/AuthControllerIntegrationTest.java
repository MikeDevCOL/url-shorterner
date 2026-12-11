package com.mikedevcol.urlshorterner.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.mikedevcol.urlshorterner.models.Role;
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
  private PasswordEncoder passwordEncoder;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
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
}
