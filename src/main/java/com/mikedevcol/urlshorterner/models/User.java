package com.mikedevcol.urlshorterner.models;

import java.util.Collection;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@EqualsAndHashCode(exclude = { "role", "refreshTokens" })
@ToString(exclude = { "role", "refreshTokens" })
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
@Entity
@Builder
public class User implements UserDetails {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false, length = 200)
  private String password;

  @ManyToOne
  private Role role;

  @OneToMany(mappedBy = "user")
  private Set<RefreshToken> refreshTokens;

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    String roleName = role.getRoleName();

    // TODO: validate second branch
    String authority = roleName.startsWith("ROLE_") ? roleName : "ROLE_".concat(roleName);
    return Set.of(new SimpleGrantedAuthority(authority));
  }

  @Override
  public @Nullable String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return email;
  }

}
