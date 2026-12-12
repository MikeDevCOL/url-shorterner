package com.mikedevcol.urlshorterner.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikedevcol.urlshorterner.models.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

}