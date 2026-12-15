package com.volunteerhub.controller;

import com.volunteerhub.model.User;
import com.volunteerhub.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public ProfileController(UserRepository users, PasswordEncoder encoder) {
        this.users = users; this.encoder = encoder;
    }

    @GetMapping("/profile")
    public String page(Authentication auth, Model model) {
        model.addAttribute("user", users.findByEmail(auth.getName()).orElseThrow());
        return "profile";
    }

    @PostMapping("/profile")
    public String update(@RequestParam String name,
                         @RequestParam(defaultValue = "") String currentPassword,
                         @RequestParam(defaultValue = "") String newPassword,
                         Authentication auth, RedirectAttributes ra) {
        User me = users.findByEmail(auth.getName()).orElseThrow();
        me.setName(name);
        if (!newPassword.isBlank()) {
            if (!encoder.matches(currentPassword, me.getPassword())) {   // Rule: must know old password
                ra.addFlashAttribute("error", "Current password is wrong.");
                return "redirect:/profile";
            }
            me.setPassword(encoder.encode(newPassword));
        }
        users.save(me);
        ra.addFlashAttribute("msg", "Profile updated.");
        return "redirect:/profile";
    }
}