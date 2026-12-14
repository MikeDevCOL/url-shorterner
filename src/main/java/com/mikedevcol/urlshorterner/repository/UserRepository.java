package com.mikedevcol.urlshorterner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mikedevcol.urlshorterner.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByEmail(String email);

  @Query("""
        SELECT u
        FROM User u
        JOIN u.refreshTokens r
        WHERE r.token = :token
      """)
  Optional<User> findByToken(@Param("token") String token);
}
