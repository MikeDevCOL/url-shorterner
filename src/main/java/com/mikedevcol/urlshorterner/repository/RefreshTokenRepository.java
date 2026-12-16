package com.mikedevcol.urlshorterner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mikedevcol.urlshorterner.models.RefreshToken;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

  Optional<RefreshToken> findByToken(String token);

  @Modifying
  @Query("""
          UPDATE
            RefreshToken r SET r.isActive = false WHERE r.token = :token AND r.isActive = true
      """)
  int revokeTokenByTokenValue(@Param("token") String token);

}