package com.dev.userhub.exception;

import com.dev.userhub.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    // ─── Detección del tipo de request ─────────────────────────────────────────

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    // ─── 404 — Usuario no encontrado ───────────────────────────────────────────

    @ExceptionHandler(UserNotFoundException.class)
    public Object handleUserNotFound(UserNotFoundException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(404, "No encontrado", ex.getMessage()));
        }
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    // ─── 409 — Conflicto de username o email ───────────────────────────────────

    @ExceptionHandler({UsernameAlreadyExistsException.class, EmailAlreadyExistsException.class})
    public Object handleConflict(RuntimeException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse(409, "Conflicto", ex.getMessage()));
        }
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    // ─── 400 — Errores de validación (@Valid en API REST) ──────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors()
                    .stream()
                    .collect(Collectors.toMap(
                            FieldError::getField,
                            fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Inválido",
                            (existing, replacement) -> existing
                    ));
            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "status", 400,
                            "error", "Errores de validación",
                            "fields", fieldErrors
                    ));
        }
        // En controllers web, Spring MVC maneja la validación vía BindingResult
        return ResponseEntity.badRequest().build();
    }

    // ─── 403 — Acceso denegado ─────────────────────────────────────────────────

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse(403, "Acceso denegado", "No tenés permisos para realizar esta acción"));
        }
        return new ModelAndView("error/403");
    }

    // ─── 500 — Error genérico ──────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public Object handleGeneric(Exception ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(500, "Error interno", "Ocurrió un error inesperado"));
        }
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("message", "Ocurrió un error inesperado en el servidor");
        return mav;
    }
}
