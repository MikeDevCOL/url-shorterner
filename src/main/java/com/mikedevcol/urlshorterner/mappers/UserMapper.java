package com.mikedevcol.urlshorterner.mappers;

import org.springframework.stereotype.Component;

import com.mikedevcol.urlshorterner.dtos.UserRequest;
import com.mikedevcol.urlshorterner.dtos.UserResponse;
import com.mikedevcol.urlshorterner.models.User;

@Component
public class UserMapper {

  public User toEntity(UserRequest userRequest) {
    return User.builder()
        .email(userRequest.email())
        .password(userRequest.password())
        .build();
  }

  public UserResponse toDto(User user) {
    var roleName = user.getRole() == null ? null : user.getRole().getRoleName();
    return new UserResponse(user.getId(), user.getEmail(), roleName);
  }

}
