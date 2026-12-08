package com.mikedevcol.urlshorterner.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

  @Mock
  private UserService userService;

  @InjectMocks
  private AuthService authService;

  @Test
  void shouldRegisterAnLightUserWhenUserDataIsValid() {
    final var userRequest = new UserRequest("test@test.com", "test_password");
    final var userResponse = new UserResponse(
        1L,
        "test@test.com",
        "ROLE_LIGHT_USER");

    when(userService.createLightUser(userRequest)).thenReturn(userResponse);

    final var result = authService.registerUser(userRequest);

    assertEquals(userResponse, result);
  }

}
