package com.mikedevcol.urlshorterner.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class DevSecurityConfig {

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http) {
    return http
        .csrf(CsrfConfigurer::disable)
        .authorizeHttpRequests(auth -> {
          auth.requestMatchers("/h2-console/**").permitAll();
          auth.requestMatchers("/api/v1/auth/**").permitAll();
          auth.anyRequest().permitAll();
        })
        .headers(headers -> headers.frameOptions(FrameOptionsConfig::disable))
        .build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }
}
