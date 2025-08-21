package com.diesgut.webflux.security.user.application.dto;

import java.util.List;

public record UserResponse(Long id, String username, boolean enabled, List<String> roles) {}

