package com.mikedevcol.urlshorterner.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikedevcol.urlshorterner.models.User;

public interface UserRepository extends JpaRepository<User, Long> {

}
