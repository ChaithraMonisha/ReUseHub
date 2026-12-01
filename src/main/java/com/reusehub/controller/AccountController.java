package com.reusehub.controller;

import com.reusehub.entity.AppUser;
import com.reusehub.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountController(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Open My Account page
    @GetMapping
    public String accountPage(
            Authentication authentication,
            Model model) {

        AppUser user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        model.addAttribute("user", user);

        return "account";
    }

    // Update profile information
    @PostMapping("/update")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        AppUser user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        if (fullName == null || fullName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "Full name is required.");

            return "redirect:/account";
        }

        if (fullName.trim().length() > 100) {
            redirectAttributes.addFlashAttribute(
                    "error", "Name must not exceed 100 characters.");

            return "redirect:/account";
        }

        if (phone != null && phone.length() > 15) {
            redirectAttributes.addFlashAttribute(
                    "error", "Phone number is too long.");

            return "redirect:/account";
        }

        if (address != null && address.length() > 500) {
            redirectAttributes.addFlashAttribute(
                    "error", "Address is too long.");

            return "redirect:/account";
        }

        user.setFullName(fullName.trim());
        user.setPhone(phone);
        user.setAddress(address);

        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Profile updated successfully!");

        return "redirect:/account";
    }

    // Change password
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        AppUser user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        if (!passwordEncoder.matches(
                currentPassword, user.getPassword())) {

            redirectAttributes.addFlashAttribute(
                    "error", "Current password is incorrect.");

            return "redirect:/account";
        }

        if (newPassword == null || newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "New password must contain at least 8 characters.");

            return "redirect:/account";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute(
                    "error", "New passwords do not match.");

            return "redirect:/account";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute(
                "success", "Password changed successfully!");

        return "redirect:/account";
    }
}