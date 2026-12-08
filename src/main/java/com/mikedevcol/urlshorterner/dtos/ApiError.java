package com.mikedevcol.urlshorterner.dtos;

import java.time.Instant;

public record ApiError(
    int status,
    String error,
    String message,
    Instant timestamp) {
}