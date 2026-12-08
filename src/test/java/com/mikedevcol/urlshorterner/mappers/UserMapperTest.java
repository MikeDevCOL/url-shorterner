package com.mikedevcol.urlshorterner.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.models.User;

class UserMapperTest {

  private final UserMapper userMapper = new UserMapper();

  @Test
  void mapsRequestToEntity() {
    var request = new UserRequest("mike@example.com", "hashed-password");

    var user = userMapper.toEntity(request);

    assertEquals(request.email(), user.getEmail());
    assertEquals(request.password(), user.getPassword());
  }

  @Test
  void mapsEntityToResponse() {
    var user = User.builder()
        .id(7L)
        .email("mike@example.com")
        .role(new Role(1, "ROLE_USER"))
        .build();

    UserResponse response = userMapper.toDto(user);

    assertEquals(7L, response.id());
    assertEquals("mike@example.com", response.email());
    assertEquals("ROLE_USER", response.role());
  }
}