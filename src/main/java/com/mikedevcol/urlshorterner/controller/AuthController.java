package com.mikedevcol.urlshorterner.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.services.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @ResponseStatus(code = HttpStatus.CREATED)
  @PostMapping("/sign-up")
  public UserResponse registerUser(@Valid @RequestBody(required = true) UserRequest userRequest) {
    return authService.registerUser(userRequest);
  }

}
