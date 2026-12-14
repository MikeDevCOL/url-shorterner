package com.mikedevcol.urlshorterner.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.mikedevcol.urlshorterner.dtos.LoginRequest;
import com.mikedevcol.urlshorterner.dtos.TokenResponse;
import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.services.AuthService;
import com.mikedevcol.urlshorterner.services.TokenService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;
  private final AuthenticationManager authenticationManager;
  private final TokenService tokenService;

  @Value("${jwt.refresh-expiration}")
  private long refreshTokenExpiration;

  @ResponseStatus(code = HttpStatus.CREATED)
  @PostMapping("/sign-up")
  public UserResponse registerUser(@Valid @RequestBody(required = true) UserRequest userRequest) {
    return authService.registerUser(userRequest);
  }

  // TODO: Invalidate old refreshToken using token rotation
  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
    Authentication auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.password()));

    var token = tokenService.generateRefreshToken(auth);

    ResponseCookie refreshTokenCookie = ResponseCookie.from("refresh_token", token)
        .httpOnly(true)
        .secure(true)
        .sameSite("strict")
        .path("/api/v1/auth")
        .maxAge(refreshTokenExpiration)
        .build();

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
        .body(new TokenResponse(tokenService.generateToken(auth)));
  }

}
