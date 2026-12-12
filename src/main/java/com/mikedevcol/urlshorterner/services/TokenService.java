package com.mikedevcol.urlshorterner.services;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikedevcol.urlshorterner.models.RefreshToken;
import com.mikedevcol.urlshorterner.models.User;
import com.mikedevcol.urlshorterner.repository.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenService {

  private final JwtEncoder encoder;
  private final RefreshTokenRepository refreshTokenRepository;
  private final UserService userService;

  @Value("${jwt.expiration}")
  private long accessTokenExpiration;

  @Value("${jwt.refresh-expiration}")
  private long refreshTokenExpiration;

  public String generateToken(Authentication authentication) {
    Instant now = Instant.now();

    List<String> roles = authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .toList();

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer("mi-app")
        .issuedAt(now)
        .expiresAt(now.plusSeconds(accessTokenExpiration))
        .subject(authentication.getName())
        .claim("roles", roles)
        .build();

    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

    return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  @Transactional
  public String generateRefreshToken(Authentication authentication) {
    byte[] bytes = new byte[32];

    SecureRandom secureRandom = new SecureRandom();
    secureRandom.nextBytes(bytes);

    var tokenValue = Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(bytes);

    var userDetails = userService.loadUserByUsername(authentication.getName());

    var currentLocalDateTime = LocalDateTime.now();

    var tokenEntity = new RefreshToken(
        null, tokenValue,
        true,
        (User) userDetails,
        currentLocalDateTime,
        currentLocalDateTime.plusSeconds(refreshTokenExpiration));

    return refreshTokenRepository.save(tokenEntity).getToken();
  }
}