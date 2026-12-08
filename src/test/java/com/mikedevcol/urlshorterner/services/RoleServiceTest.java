package com.mikedevcol.urlshorterner.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mikedevcol.urlshorterner.exception.DataNotFoundException;
import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

  @Mock
  private RoleRepository repository;

  @InjectMocks
  private RoleService service;

  @Test
  void shouldGetRoleByRoleNameSuccessfullyWhenRoleExists() {

    final var roleName = "ROLE_LIGHT_USER";

    final Role role = new Role(1, roleName);

    when(repository.findByRoleName(roleName)).thenReturn(Optional.of(role));

    var result = service.getRoleByName(roleName);

    assertEquals(role, result);

  }

  @Test
  void shouldThrowDataNotFoundExceptionWhenRoleDoesNotExist() {
    final var roleName = "non-existent-role-name";

    when(repository.findByRoleName(roleName)).thenReturn(Optional.empty());

    assertThrows(DataNotFoundException.class, () -> service.getRoleByName(roleName));
  }

}
