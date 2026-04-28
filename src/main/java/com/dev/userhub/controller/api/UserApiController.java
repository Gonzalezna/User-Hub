package com.dev.userhub.controller.api;

import com.dev.userhub.dto.UserResponseDto;
import com.dev.userhub.dto.UserUpdateDto;
import com.dev.userhub.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Perfil de usuario", description = "Operaciones del usuario autenticado sobre su propio perfil")
public class UserApiController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Ver mi perfil", description = "Devuelve los datos del usuario actualmente autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<UserResponseDto> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userService.findByUsername(userDetails.getUsername()));
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi perfil", description = "Actualiza los datos del usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<UserResponseDto> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UserUpdateDto dto) {
        UserResponseDto current = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(userService.updateUser(current.getId(), dto));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Eliminar mi cuenta", description = "Elimina la cuenta del usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cuenta eliminada"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<Void> deleteMyAccount(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserResponseDto current = userService.findByUsername(userDetails.getUsername());
        userService.deleteUser(current.getId());
        return ResponseEntity.noContent().build();
    }
}
