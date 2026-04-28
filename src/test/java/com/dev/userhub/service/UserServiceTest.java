package com.dev.userhub.service;

import com.dev.userhub.dto.*;
import com.dev.userhub.entity.User;
import com.dev.userhub.enums.Role;
import com.dev.userhub.exception.EmailAlreadyExistsException;
import com.dev.userhub.exception.UserNotFoundException;
import com.dev.userhub.exception.UsernameAlreadyExistsException;
import com.dev.userhub.mapper.UserMapper;
import com.dev.userhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService — tests unitarios")
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;

    @InjectMocks private UserService userService;

    private User user;
    private UserResponseDto responseDto;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("juan")
                .email("juan@test.com")
                .firstName("Juan")
                .lastName("Pérez")
                .role(Role.USER)
                .enabled(true)
                .build();

        responseDto = new UserResponseDto();
        responseDto.setId(1L);
        responseDto.setUsername("juan");
        responseDto.setEmail("juan@test.com");
        responseDto.setFirstName("Juan");
        responseDto.setLastName("Pérez");
        responseDto.setRole(Role.USER);
    }

    // ─── register ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register: registra el usuario correctamente")
    void register_success() {
        RegisterRequestDto dto = new RegisterRequestDto();
        dto.setUsername("juan");
        dto.setEmail("juan@test.com");
        dto.setPassword("secret123");
        dto.setFirstName("Juan");
        dto.setLastName("Pérez");

        when(userRepository.existsByUsername("juan")).thenReturn(false);
        when(userRepository.existsByEmail("juan@test.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userMapper.toUser(dto, "hashed")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        UserResponseDto result = userService.register(dto);

        assertThat(result.getUsername()).isEqualTo("juan");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("register: lanza excepción si el username ya existe")
    void register_throwsWhenUsernameExists() {
        RegisterRequestDto dto = new RegisterRequestDto();
        dto.setUsername("juan");
        dto.setEmail("otro@test.com");
        dto.setPassword("secret");

        when(userRepository.existsByUsername("juan")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(dto))
                .isInstanceOf(UsernameAlreadyExistsException.class)
                .hasMessageContaining("juan");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register: lanza excepción si el email ya existe")
    void register_throwsWhenEmailExists() {
        RegisterRequestDto dto = new RegisterRequestDto();
        dto.setUsername("nuevo");
        dto.setEmail("juan@test.com");
        dto.setPassword("secret");

        when(userRepository.existsByUsername("nuevo")).thenReturn(false);
        when(userRepository.existsByEmail("juan@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(dto))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("juan@test.com");

        verify(userRepository, never()).save(any());
    }

    // ─── findById ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById: devuelve el DTO cuando el usuario existe")
    void findById_returnsDto_whenUserExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        UserResponseDto result = userService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findById: lanza excepción cuando el usuario no existe")
    void findById_throws_whenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(99L))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ─── updateUser ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateUser: actualiza el password cuando se provee uno nuevo")
    void updateUser_updatesPassword_whenProvided() {
        UserUpdateDto dto = new UserUpdateDto();
        dto.setFirstName("Juan");
        dto.setLastName("Pérez");
        dto.setEmail("juan@test.com");
        dto.setNewPassword("nuevapass");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("nuevapass")).thenReturn("hashed_nueva");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        userService.updateUser(1L, dto);

        verify(passwordEncoder).encode("nuevapass");
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("updateUser: no cambia el password si el campo está vacío")
    void updateUser_keepsPassword_whenBlank() {
        UserUpdateDto dto = new UserUpdateDto();
        dto.setFirstName("Juan");
        dto.setLastName("Pérez");
        dto.setEmail("juan@test.com");
        dto.setNewPassword("");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        userService.updateUser(1L, dto);

        verify(passwordEncoder, never()).encode(anyString());
    }

    // ─── deleteUser ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteUser: elimina el usuario cuando existe")
    void deleteUser_success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteUser: lanza excepción cuando el usuario no existe")
    void deleteUser_throws_whenNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).deleteById(any());
    }

    // ─── findAll ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findAll: devuelve lista de todos los usuarios")
    void findAll_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(responseDto);

        List<UserResponseDto> result = userService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("juan");
    }

    // ─── getStats ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getStats: devuelve conteos correctos")
    void getStats_returnsCorrectCounts() {
        when(userRepository.countByRole(Role.USER)).thenReturn(5L);
        when(userRepository.countByRoleAndCreatedAtAfter(eq(Role.USER), any())).thenReturn(2L);

        AdminStatsDto stats = userService.getStats();

        assertThat(stats.getTotalUsers()).isEqualTo(5L);
        assertThat(stats.getUsersThisMonth()).isEqualTo(2L);
    }
}
