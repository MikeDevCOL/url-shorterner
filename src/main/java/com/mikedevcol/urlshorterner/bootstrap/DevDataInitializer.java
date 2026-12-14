package com.mikedevcol.urlshorterner.bootstrap;

import java.util.HashSet;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mikedevcol.urlshorterner.models.Role;
import com.mikedevcol.urlshorterner.models.User;
import com.mikedevcol.urlshorterner.repository.RoleRepository;
import com.mikedevcol.urlshorterner.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataInitializer implements ApplicationRunner {

  private final RoleRepository roleRepository;
  private final UserRepository userRepository;

  @Override
  public void run(ApplicationArguments args) throws Exception {

    var role = initTestRole();

    initTestUser(role);

  }

  private Role initTestRole() {
    var role = roleRepository.findByRoleName("ROLE_LIGHT_USER");

    if (role.isPresent()) {
      return role.get();
    }

    return roleRepository.save(new Role(null, "ROLE_LIGHT_USER"));
  }

  private void initTestUser(Role role) {
    if (userRepository.existsById(1L)) {
      return;
    }

    userRepository.save(new User(null, "test@test.com", "123456789", role, new HashSet<>()));
  }

}
