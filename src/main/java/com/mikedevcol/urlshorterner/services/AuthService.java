package com.mikedevcol.urlshorterner.services;

import org.springframework.stereotype.Service;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserService userService;

  public UserResponse registerUser(UserRequest userRequest) {
    return userService.createLightUser(userRequest);
  }

}
