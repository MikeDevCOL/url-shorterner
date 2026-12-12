package com.mikedevcol.urlshorterner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikedevcol.urlshorterner.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByEmail(String email);

}
