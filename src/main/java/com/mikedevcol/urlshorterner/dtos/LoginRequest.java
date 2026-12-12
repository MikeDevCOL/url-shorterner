package com.mikedevcol.urlshorterner.dtos;

public record LoginRequest(
    String email,
    String password) {
}
