package com.mikedevcol.urlshorterner.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.exception.DataNotFoundException;
import com.mikedevcol.urlshorterner.mappers.UserMapper;
import com.mikedevcol.urlshorterner.models.User;
import com.mikedevcol.urlshorterner.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

  private final UserRepository userRepository;
  private final RoleService roleService;
  private final UserMapper mapper;
  private final PasswordEncoder passwordEncoder;

  public UserResponse createLightUser(UserRequest userRequest) {

    var role = roleService.getRoleByName("ROLE_LIGHT_USER");

    var encodedPassword = passwordEncoder.encode(userRequest.password());

    var user = mapper.toEntity(new UserRequest(userRequest.email(), encodedPassword));
    user.setRole(role);

    return mapper.toDto(userRepository.save(user));
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }

  public User findUserByRefreshToken(String token) {
    return userRepository.findByToken(token)
        .orElseThrow(() -> new DataNotFoundException("User not found with the provided token"));
  }
}
