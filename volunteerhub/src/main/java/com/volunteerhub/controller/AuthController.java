package com.volunteerhub.controller;

import com.volunteerhub.model.User;
import com.volunteerhub.repository.UserRepository;
import com.volunteerhub.security.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.users = users; this.encoder = encoder; this.jwtUtil = jwtUtil;
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletResponse response, Model model) {
        User user = users.findByEmail(email).orElse(null);
        if (user == null || !encoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
        // Create JWT and store it in an HttpOnly cookie
        String token = jwtUtil.generate(user.getEmail(), user.getRole());
        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true).path("/").maxAge(3600).sameSite("Strict").build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return user.getRole().equals("ADMIN") ? "redirect:/admin/events" : "redirect:/events";
    }

    @GetMapping("/signup")
    public String signupPage() { return "signup"; }

    @PostMapping("/signup")
    public String signup(@RequestParam String name, @RequestParam String email,
                         @RequestParam String password, Model model) {
        if (users.findByEmail(email).isPresent()) {
            model.addAttribute("error", "Email already registered");
            return "signup";
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRole("USER");   // everyone who signs up is a normal user
        users.save(u);
        return "redirect:/login";
    }
}
