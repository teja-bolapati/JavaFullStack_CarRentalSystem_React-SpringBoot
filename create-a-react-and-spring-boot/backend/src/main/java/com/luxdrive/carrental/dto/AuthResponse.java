package com.luxdrive.carrental.dto;

import com.luxdrive.carrental.domain.User;

public record AuthResponse(
        String token,
        UserResponse user) {
    public static AuthResponse from(String token, User user) {
        return new AuthResponse(token, UserResponse.from(user));
    }
}
