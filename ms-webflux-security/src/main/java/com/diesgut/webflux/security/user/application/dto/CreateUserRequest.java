package com.diesgut.webflux.security.user.application.dto;

import java.util.List;

public record CreateUserRequest(String username, String password, List<String> roles) {}
