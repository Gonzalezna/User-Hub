package com.dev.userhub.controller.web;

import com.dev.userhub.dto.UserCreateDto;
import com.dev.userhub.dto.UserResponseDto;
import com.dev.userhub.dto.UserUpdateDto;
import com.dev.userhub.exception.EmailAlreadyExistsException;
import com.dev.userhub.exception.UsernameAlreadyExistsException;
import com.dev.userhub.mapper.UserMapper;
import com.dev.userhub.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final UserMapper userMapper;

    // ─── Dashboard ─────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", userService.getStats());
        return "admin/dashboard";
    }

    // ─── Perfil propio del ADMIN ────────────────────────────────────────────────

    @GetMapping("/profile")
    public String adminProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("user", userService.findByUsername(userDetails.getUsername()));
        return "admin/profile";
    }

    @GetMapping("/profile/edit")
    public String adminProfileEditForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        UserResponseDto admin = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("editForm", userMapper.toUpdateForm(admin));
        return "admin/profile-edit";
    }

    @PostMapping("/profile/edit")
    public String adminProfileEdit(@AuthenticationPrincipal UserDetails userDetails,
                                   @Valid @ModelAttribute("editForm") UserUpdateDto dto,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/profile-edit";
        }
        try {
            Long adminId = userService.findByUsername(userDetails.getUsername()).getId();
            userService.updateUser(adminId, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Perfil actualizado correctamente.");
            return "redirect:/admin/profile";
        } catch (EmailAlreadyExistsException ex) {
            bindingResult.rejectValue("email", "error.email", ex.getMessage());
            return "admin/profile-edit";
        }
    }

    // ─── Gestión de usuarios ────────────────────────────────────────────────────

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users/list";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        model.addAttribute("userForm", new UserCreateDto());
        return "admin/users/form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("userForm") UserCreateDto dto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/users/form";
        }
        try {
            userService.createUser(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Usuario creado correctamente.");
            return "redirect:/admin/users";
        } catch (UsernameAlreadyExistsException | EmailAlreadyExistsException ex) {
            bindingResult.rejectValue("username", "error.username", ex.getMessage());
            return "admin/users/form";
        }
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "admin/users/detail";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {
        UserResponseDto user = userService.findById(id);
        model.addAttribute("editForm", userMapper.toUpdateForm(user));
        model.addAttribute("userId", id);
        return "admin/users/edit";
    }

    @PostMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id,
                           @Valid @ModelAttribute("editForm") UserUpdateDto dto,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("userId", id);
            return "admin/users/edit";
        }
        try {
            userService.updateUser(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Usuario actualizado correctamente.");
            return "redirect:/admin/users/" + id;
        } catch (EmailAlreadyExistsException ex) {
            bindingResult.rejectValue("email", "error.email", ex.getMessage());
            model.addAttribute("userId", id);
            return "admin/users/edit";
        }
    }

    @PostMapping("/users/{id}/ban")
    public String toggleBan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean nowEnabled = userService.toggleBan(id).isEnabled();
        String msg = nowEnabled ? "Usuario desbaneado correctamente." : "Usuario baneado correctamente.";
        redirectAttributes.addFlashAttribute("successMessage", msg);
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "Usuario eliminado correctamente.");
        return "redirect:/admin/users";
    }
}
