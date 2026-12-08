
package com.mikedevcol.urlshorterner.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.mappers.UserMapper;
import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.models.User;
import com.mikedevcol.urlshorterner.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private RoleService roleService;

  @Mock
  private UserMapper mapper;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private UserService userService;

  @Test
  void shouldCreateLightUserSuccessfullyWhenCreationDataIsValid() {

    var userRequest = new UserRequest("test@test.com", "test_password");
    var encodedRequest = new UserRequest("test@test.com", "encoded_password");

    var role = new Role(1, "ROLE_LIGHT_USER");
    var user = new User(1L, "test@test.com", "encoded_password", role);

    var userResponse = new UserResponse(
        1L,
        "test@test.com",
        "ROLE_LIGHT_USER");

    when(roleService.getRoleByName("ROLE_LIGHT_USER"))
        .thenReturn(role);

    when(passwordEncoder.encode("test_password"))
        .thenReturn("encoded_password");

    when(mapper.toEntity(encodedRequest))
        .thenReturn(user);

    when(userRepository.save(user))
        .thenReturn(user);

    when(mapper.toDto(user))
        .thenReturn(userResponse);

    var result = userService.createLightUser(userRequest);

    assertEquals(userResponse, result);

    verify(userRepository).save(user);
  }
}
