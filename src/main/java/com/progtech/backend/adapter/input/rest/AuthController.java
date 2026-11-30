package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.AuthUserCase;
import com.progtech.backend.core.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUserCase authUserCase;
    private final AuthService authService;

    public AuthController(AuthUserCase authUserCase, AuthService authService) {
        this.authUserCase = authUserCase;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody AuthUserCase.AuthUserCaseCommand command) {
        User createdUser = authUserCase.createUser(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> listAllUsers() {
        List<User> users = authService.listAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> findUserById(@PathVariable Long id) {
        return authService.findUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}