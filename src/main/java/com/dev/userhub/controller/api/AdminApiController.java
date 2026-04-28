package com.dev.userhub.controller.api;

import com.dev.userhub.dto.AdminStatsDto;
import com.dev.userhub.dto.UserCreateDto;
import com.dev.userhub.dto.UserResponseDto;
import com.dev.userhub.dto.UserUpdateDto;
import com.dev.userhub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Administración", description = "Operaciones de administración de usuarios (requiere rol ADMIN)")
public class AdminApiController {

    private final UserService userService;

    // ─── Estadísticas ──────────────────────────────────────────────────────────

    @GetMapping("/stats")
    @Operation(summary = "Estadísticas generales", description = "Total de usuarios comunes y registros del mes actual")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<AdminStatsDto> getStats() {
        return ResponseEntity.ok(userService.getStats());
    }

    // ─── Listar todos los usuarios ─────────────────────────────────────────────

    @GetMapping("/users")
    @Operation(summary = "Listar todos los usuarios", description = "Devuelve la lista completa de todos los usuarios del sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    // ─── Obtener usuario por ID ────────────────────────────────────────────────

    @GetMapping("/users/{id}")
    @Operation(summary = "Obtener usuario por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<UserResponseDto> getUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // ─── Crear usuario ─────────────────────────────────────────────────────────

    @PostMapping("/users")
    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario con el rol especificado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o conflicto de username/email"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    // ─── Actualizar usuario ────────────────────────────────────────────────────

    @PutMapping("/users/{id}")
    @Operation(summary = "Actualizar usuario", description = "Actualiza los datos de cualquier usuario por su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<UserResponseDto> updateUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @Valid @RequestBody UserUpdateDto dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    // ─── Banear / Desbanear usuario ────────────────────────────────────────────

    @PatchMapping("/users/{id}/ban")
    @Operation(summary = "Banear / Desbanear usuario",
            description = "Alterna el estado enabled del usuario. Si estaba activo lo banea, si estaba baneado lo desbanea.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<UserResponseDto> toggleBan(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        return ResponseEntity.ok(userService.toggleBan(id));
    }

    // ─── Eliminar usuario ──────────────────────────────────────────────────────

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Eliminar usuario", description = "Elimina permanentemente a un usuario del sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
