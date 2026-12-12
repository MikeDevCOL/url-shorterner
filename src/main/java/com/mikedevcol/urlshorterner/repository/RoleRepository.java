package com.mikedevcol.urlshorterner.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikedevcol.urlshorterner.models.Role;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

  Optional<Role> findByRoleName(String roleName);

  boolean existsByRoleName(String roleName);

}
