package com.mikedevcol.urlshorterner.controller;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mikedevcol.urlshorterner.services.TokenService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/token/refresh")
@RequiredArgsConstructor
public class RefreshTokenController {

	private final TokenService service;

	@Value("${jwt.refresh-expiration}")
	private long refreshTokenExpiration;

	@PostMapping("/rotate")
	public ResponseEntity<Map<String, String>> rotateToken(@CookieValue("refresh_token") String refreshToken) {

		var newRefreshToken = service.rotateRefreshToken(refreshToken);

		var user = newRefreshToken.getUser();

		Collection<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(user.getRole().getRoleName()));

		Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);

		var newAccessToken = service.generateToken(authentication);

		ResponseCookie refreshTokenCookie = ResponseCookie.from("refresh_token", newRefreshToken.getToken())
				.httpOnly(true)
				.secure(true)
				.maxAge(refreshTokenExpiration)
				.sameSite("strict")
				.path("/api/v1/token/refresh")
				.build();

		Map<String, String> response = new HashMap<>();

		response.put("message", "Refresh token has been rotated successfully");
		response.put("newAccessToken", newAccessToken);

		return ResponseEntity
				.ok()
				.header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
				.body(response);
	}

}
