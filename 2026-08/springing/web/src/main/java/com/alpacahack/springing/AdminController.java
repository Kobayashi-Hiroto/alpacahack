package com.alpacahack.springing;

import java.net.URI;
import java.util.UUID;

import com.alpacahack.springing.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SEE_OTHER;

@Controller
public class AdminController {
    private final UserService users;

    public AdminController(UserService users) {
        this.users = users;
    }

    @GetMapping("/admin")
    public String index(Model model) {
        var flag = "Alpaca{REDACTED}";
        model.addAttribute("flag", flag);
        return "admin/index";
    }

    @GetMapping("/admin/users")
    public String userList(Model model) {
        model.addAttribute("users", users.findAll());
        return "admin/users";
    }

    @PostMapping("/admin/users/{userid}")
    public ResponseEntity<Void> changeRole(
            @PathVariable UUID userid,
            @RequestParam String role) {
        users.changeRole(userid, role)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "user not found"));
        return ResponseEntity.status(SEE_OTHER)
                .location(URI.create("/admin/users"))
                .build();
    }

}
