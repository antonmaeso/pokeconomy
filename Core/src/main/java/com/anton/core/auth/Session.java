package com.anton.core.auth;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Session(
    String username,
    String sessionId,
    Instant loginAt
) {
    // Validate required fields on construction
    public Session {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(loginAt, "loginAt");
    }

    public Session(String username) {
        this(username, UUID.randomUUID().toString(), Instant.now());
    }
}
