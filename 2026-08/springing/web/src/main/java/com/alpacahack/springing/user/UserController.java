package com.alpacahack.springing.user;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.SEE_OTHER;

@Controller
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/")
    public String index(Authentication authentication, Model model) {
        User user = users.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("username", authentication.getName());
        model.addAttribute("userId", user.id());
        model.addAttribute("role", user.role());
        return "index";
    }

    @GetMapping("/user/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/user/register")
    public ResponseEntity<Void> register(
            @RequestParam String username,
            @RequestParam String password) {
        if (username.strip().isBlank() || password.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "username and password are required");
        }
        users.register(username.strip(), password)
                .orElseThrow(() -> new ResponseStatusException(CONFLICT, "username already exists"));
        return ResponseEntity.status(SEE_OTHER)
                .location(URI.create("/user/login"))
                .build();
    }

    @GetMapping("/user/login")
    public String loginForm() {
        return "login";
    }
}
