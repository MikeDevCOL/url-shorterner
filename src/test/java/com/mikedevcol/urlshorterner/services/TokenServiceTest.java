package com.mikedevcol.urlshorterner.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.inOrder;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.mikedevcol.urlshorterner.exception.DataNotFoundException;
import com.mikedevcol.urlshorterner.exception.InvalidTokenException;
import com.mikedevcol.urlshorterner.models.RefreshToken;
import com.mikedevcol.urlshorterner.models.User;
import com.mikedevcol.urlshorterner.repository.RefreshTokenRepository;

@ExtendWith(MockitoExtension.class)
public class TokenServiceTest {

    @Mock
    private JwtEncoder encoder;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TokenService tokenService;

    private static final long REFRESH_TOKEN_EXPIRATION = 604800L;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tokenService, "refreshTokenExpiration", REFRESH_TOKEN_EXPIRATION);
    }

    @Test
    void shouldGenerateAndPersistRefreshToken() {
        var user = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("encoded-password")
                .build();

        when(authentication.getName()).thenReturn("test@test.com");
        when(userService.loadUserByUsername("test@test.com")).thenReturn(user);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = tokenService.generateRefreshToken(authentication);

        assertFalse(result.isBlank());
        assertEquals(43, result.length());
        assertEquals(32, Base64.getUrlDecoder().decode(result).length);

        var captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());

        var savedToken = captor.getValue();
        assertEquals(result, savedToken.getToken());
        assertTrue(savedToken.isActive());
        assertSame(user, savedToken.getUser());
        assertTrue(savedToken.getExpiresAt().isAfter(savedToken.getIssuedAt()));
        assertEquals(savedToken.getIssuedAt().plusSeconds(REFRESH_TOKEN_EXPIRATION), savedToken.getExpiresAt());
    }

    @Test
    void shouldThrowWhenUserCannotBeFound() {
        when(authentication.getName()).thenReturn("missing@test.com");
        when(userService.loadUserByUsername("missing@test.com"))
                .thenThrow(new UsernameNotFoundException("User not found"));

        assertThrows(UsernameNotFoundException.class,
                () -> tokenService.generateRefreshToken(authentication));

        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void shouldPropagateRepositoryErrorWhenSavingRefreshToken() {
        var user = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("encoded-password")
                .build();

        when(authentication.getName()).thenReturn("test@test.com");
        when(userService.loadUserByUsername("test@test.com")).thenReturn(user);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenThrow(new IllegalStateException("Database unavailable"));

        var exception = assertThrows(IllegalStateException.class,
                () -> tokenService.generateRefreshToken(authentication));

        assertEquals("Database unavailable", exception.getMessage());
    }

    @Test
    void shouldRevokeCurrentTokenAndPersistReplacement() {
        String currentToken = "current-refresh-token";
        User user = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("encoded-password")
                .build();
        when(refreshTokenRepository.revokeTokenByTokenValue(currentToken)).thenReturn(1);
        when(userService.findUserByRefreshToken(currentToken)).thenReturn(user);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String replacementToken = tokenService.rotateRefreshToken(currentToken).getToken();

        assertFalse(replacementToken.isBlank());
        assertEquals(43, replacementToken.length());
        assertEquals(32, Base64.getUrlDecoder().decode(replacementToken).length);

        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        InOrder inOrder = inOrder(refreshTokenRepository, userService);
        inOrder.verify(refreshTokenRepository).revokeTokenByTokenValue(currentToken);
        inOrder.verify(userService).findUserByRefreshToken(currentToken);
        inOrder.verify(refreshTokenRepository).save(tokenCaptor.capture());

        RefreshToken savedToken = tokenCaptor.getValue();
        assertEquals(replacementToken, savedToken.getToken());
        assertTrue(savedToken.isActive());
        assertSame(user, savedToken.getUser());
        assertTrue(savedToken.getExpiresAt().isAfter(savedToken.getIssuedAt()));
        assertEquals(savedToken.getIssuedAt().plusSeconds(REFRESH_TOKEN_EXPIRATION), savedToken.getExpiresAt());
    }

    @Test
    void shouldThrowWhenCurrentRefreshTokenCannotBeRevoked() {
        String currentToken = "missing-refresh-token";
        when(refreshTokenRepository.revokeTokenByTokenValue(currentToken)).thenReturn(0);

        InvalidTokenException exception = assertThrows(InvalidTokenException.class,
                () -> tokenService.rotateRefreshToken(currentToken));

        assertEquals("Invalid refresh token", exception.getMessage());
        verify(userService, never()).findUserByRefreshToken(any());
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void shouldPropagateErrorWhenRevokingCurrentRefreshToken() {
        String currentToken = "current-refresh-token";
        when(refreshTokenRepository.revokeTokenByTokenValue(currentToken))
                .thenThrow(new IllegalStateException("Database unavailable"));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> tokenService.rotateRefreshToken(currentToken));

        assertEquals("Database unavailable", exception.getMessage());
        verify(userService, never()).findUserByRefreshToken(any());
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void shouldNotPersistReplacementWhenUserCannotBeFound() {
        String currentToken = "current-refresh-token";
        when(refreshTokenRepository.revokeTokenByTokenValue(currentToken)).thenReturn(1);
        when(userService.findUserByRefreshToken(currentToken))
                .thenThrow(new DataNotFoundException("User not found with the provided token"));

        DataNotFoundException exception = assertThrows(DataNotFoundException.class,
                () -> tokenService.rotateRefreshToken(currentToken));

        assertEquals("User not found with the provided token", exception.getMessage());
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    @Test
    void shouldPropagateErrorWhenSavingReplacementRefreshToken() {
        String currentToken = "current-refresh-token";
        User user = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("encoded-password")
                .build();
        when(refreshTokenRepository.revokeTokenByTokenValue(currentToken)).thenReturn(1);
        when(userService.findUserByRefreshToken(currentToken)).thenReturn(user);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenThrow(new IllegalStateException("Database unavailable"));

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> tokenService.rotateRefreshToken(currentToken));

        assertEquals("Database unavailable", exception.getMessage());
        verify(refreshTokenRepository).revokeTokenByTokenValue(currentToken);
        verify(userService).findUserByRefreshToken(currentToken);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }
}
