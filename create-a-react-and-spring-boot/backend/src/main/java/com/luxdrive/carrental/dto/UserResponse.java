package com.luxdrive.carrental.dto;

import com.luxdrive.carrental.domain.User;
import com.luxdrive.carrental.domain.UserRole;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        UserRole role) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.getRole());
    }
}
