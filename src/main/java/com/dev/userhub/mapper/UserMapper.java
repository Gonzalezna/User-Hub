package com.dev.userhub.mapper;

import com.dev.userhub.dto.*;
import com.dev.userhub.entity.User;
import com.dev.userhub.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // ─── Entity → Response DTO ─────────────────────────────────────────────────

    public UserResponseDto toResponse(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRole(user.getRole());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }

    // ─── Response DTO → Update form (pre-relleno para edición) ────────────────

    public UserUpdateDto toUpdateForm(UserResponseDto source) {
        UserUpdateDto form = new UserUpdateDto();
        form.setFirstName(source.getFirstName());
        form.setLastName(source.getLastName());
        form.setEmail(source.getEmail());
        return form;
    }

    // ─── Register DTO → nueva entidad User (rol USER fijo) ────────────────────

    public User toUser(RegisterRequestDto dto, String encodedPassword) {
        return User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(encodedPassword)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .role(Role.USER)
                .enabled(true)
                .build();
    }

    // ─── Create DTO → nueva entidad User (rol elegido por ADMIN) ──────────────

    public User toUser(UserCreateDto dto, String encodedPassword) {
        return User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(encodedPassword)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .role(dto.getRole())
                .enabled(true)
                .build();
    }
}
