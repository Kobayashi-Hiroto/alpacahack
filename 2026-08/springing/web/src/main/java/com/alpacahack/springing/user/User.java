package com.alpacahack.springing.user;

import java.util.UUID;

public record User(UUID id, String username, String passwordHash, String role) {
}
