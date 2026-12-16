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

import com.mikedevcol.urlshorterner.exception.DataNotFoundException;
import com.mikedevcol.urlshorterner.exception.InvalidTokenException;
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

  public RefreshToken findTokenEntityByToken(String token) {
    return refreshTokenRepository.findByToken(token).orElseThrow(() -> new DataNotFoundException("Cannot find token"));
  }

  @Transactional
  public String generateRefreshToken(Authentication authentication) {

    var userDetails = userService.loadUserByUsername(authentication.getName());

    return buildRefreshToken((User) userDetails).getToken();
  }

  @Transactional
  public RefreshToken rotateRefreshToken(String currentRefreshToken) {
    int result = refreshTokenRepository.revokeTokenByTokenValue(currentRefreshToken);

    // TODO: Revoke all tokens by user after this
    if (result == 0) {
      throw new InvalidTokenException("Invalid refresh token");
    }

    var user = userService.findUserByRefreshToken(currentRefreshToken);

    return buildRefreshToken(user);
  }

  private RefreshToken buildRefreshToken(User user) {

    byte[] bytes = new byte[32];
    SecureRandom secureRandom = new SecureRandom();
    secureRandom.nextBytes(bytes);

    var tokenValue = Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(bytes);

    return persistBuiltToken(tokenValue, user);
  }

  private RefreshToken persistBuiltToken(String token, User user) {

    var currentLocalDateTime = LocalDateTime.now();

    var tokenEntity = new RefreshToken(
        null,
        token,
        true,
        user,
        currentLocalDateTime,
        currentLocalDateTime.plusSeconds(refreshTokenExpiration));

    return refreshTokenRepository.save(tokenEntity);

  }
}