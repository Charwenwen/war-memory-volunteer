package com.memory.site.security;

public record AuthPrincipal(
        Long id,
        String username,
        String displayName,
        String role,
        String contact,
        String token
) {}
