package com.dev.userhub.service;

import com.dev.userhub.dto.*;
import com.dev.userhub.entity.User;
import com.dev.userhub.enums.Role;
import com.dev.userhub.exception.EmailAlreadyExistsException;
import com.dev.userhub.exception.UserNotFoundException;
import com.dev.userhub.exception.UsernameAlreadyExistsException;
import com.dev.userhub.mapper.UserMapper;
import com.dev.userhub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    // ─── Registro público (rol USER) ───────────────────────────────────────────

    @Transactional
    public UserResponseDto register(RegisterRequestDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UsernameAlreadyExistsException(dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }
        User user = userMapper.toUser(dto, passwordEncoder.encode(dto.getPassword()));
        return userMapper.toResponse(userRepository.save(user));
    }

    // ─── Creación directa por ADMIN ────────────────────────────────────────────

    @Transactional
    public UserResponseDto createUser(UserCreateDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UsernameAlreadyExistsException(dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }
        User user = userMapper.toUser(dto, passwordEncoder.encode(dto.getPassword()));
        return userMapper.toResponse(userRepository.save(user));
    }

    // ─── Consultas ─────────────────────────────────────────────────────────────

    public UserResponseDto findById(Long id) {
        return userMapper.toResponse(getUserOrThrow(id));
    }

    public UserResponseDto findByUsername(String username) {
        return userMapper.toResponse(
                userRepository.findByUsername(username)
                        .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado: " + username))
        );
    }

    public List<UserResponseDto> findAll() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public List<UserResponseDto> findAllUsers() {
        return userRepository.findAllByRole(Role.USER)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    // ─── Actualización ─────────────────────────────────────────────────────────

    @Transactional
    public UserResponseDto updateUser(Long id, UserUpdateDto dto) {
        User user = getUserOrThrow(id);

        if (!user.getEmail().equals(dto.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());

        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    // ─── Ban / Unban ────────────────────────────────────────────────────────────

    @Transactional
    public UserResponseDto toggleBan(Long id) {
        User user = getUserOrThrow(id);
        user.setEnabled(!user.isEnabled());
        return userMapper.toResponse(userRepository.save(user));
    }

    // ─── Eliminación ───────────────────────────────────────────────────────────

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    // ─── Estadísticas (panel ADMIN) ────────────────────────────────────────────

    public AdminStatsDto getStats() {
        long total = userRepository.countByRole(Role.USER);
        long thisMonth = userRepository.countByRoleAndCreatedAtAfter(
                Role.USER,
                LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay()
        );
        return new AdminStatsDto(total, thisMonth);
    }

    // ─── Helpers privados ──────────────────────────────────────────────────────

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
