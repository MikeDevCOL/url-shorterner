package com.mikedevcol.urlshorterner.services;

import org.springframework.stereotype.Service;

import com.mikedevcol.urlshorterner.exception.DataNotFoundException;
import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleService {

  private final RoleRepository roleRepository;

  public Role getRoleByName(String roleName) {
    return roleRepository.findByRoleName(roleName)
        .orElseThrow(() -> new DataNotFoundException("Role not found"));
  }

}
