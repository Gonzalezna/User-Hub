package com.dev.userhub.controller.web;

import com.dev.userhub.dto.UserResponseDto;
import com.dev.userhub.dto.UserUpdateDto;
import com.dev.userhub.exception.EmailAlreadyExistsException;
import com.dev.userhub.mapper.UserMapper;
import com.dev.userhub.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("user", userService.findByUsername(userDetails.getUsername()));
        return "user/profile";
    }

    @GetMapping("/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        UserResponseDto user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("editForm", userMapper.toUpdateForm(user));
        return "user/edit";
    }

    @PostMapping("/edit")
    public String edit(@AuthenticationPrincipal UserDetails userDetails,
                       @Valid @ModelAttribute("editForm") UserUpdateDto dto,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "user/edit";
        }
        try {
            Long userId = userService.findByUsername(userDetails.getUsername()).getId();
            userService.updateUser(userId, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Perfil actualizado correctamente.");
            return "redirect:/profile";
        } catch (EmailAlreadyExistsException ex) {
            bindingResult.rejectValue("email", "error.email", ex.getMessage());
            return "user/edit";
        }
    }

    @PostMapping("/delete")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
                         HttpServletRequest request) {
        Long userId = userService.findByUsername(userDetails.getUsername()).getId();
        userService.deleteUser(userId);
        new SecurityContextLogoutHandler().logout(request, null, null);
        return "redirect:/login?deleted";
    }
}
