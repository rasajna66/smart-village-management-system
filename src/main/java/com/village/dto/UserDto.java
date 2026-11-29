package com.village.dto;

import com.village.entity.Role;
import com.village.entity.User;
import java.time.LocalDateTime;

public record UserDto(
        Long userId,
        String name,
        String email,
        String phone,
        String address,
        Role role,
        LocalDateTime createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
