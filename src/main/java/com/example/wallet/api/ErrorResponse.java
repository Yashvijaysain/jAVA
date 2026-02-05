package com.example.wallet.api;

import java.time.Instant;

public record ErrorResponse(String code, String message, Instant timestamp) {
}
