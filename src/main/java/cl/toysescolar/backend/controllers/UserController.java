package cl.toysescolar.backend.controllers;

import cl.toysescolar.backend.dto.UserCreateRequest;
import cl.toysescolar.backend.dto.UserRoleUpdateRequest;
import cl.toysescolar.backend.dto.UserSummary;
import cl.toysescolar.backend.models.User;
import cl.toysescolar.backend.repositories.UserRepository;
import cl.toysescolar.backend.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Operation(summary = "Mi perfil")
    @GetMapping("/me")
    public ResponseEntity<User> me(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Listar usuarios")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserSummary>> list() {
        return ResponseEntity.ok(userService.listAll());
    }

    @Operation(summary = "Detalle de usuario")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummary> get(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @Operation(summary = "Cambiar rol de usuario")
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummary> changeRole(@PathVariable Long id, @RequestBody UserRoleUpdateRequest request) {
        return ResponseEntity.ok(userService.updateRole(id, request));
    }

    @Operation(summary = "Bloquear/Desbloquear usuario")
    @PutMapping("/{id}/toggle-lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummary> toggleLock(@PathVariable Long id) {
        return ResponseEntity.ok(userService.toggleLock(id));
    }

    @Operation(summary = "Crear usuario")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummary> create(@Valid @RequestBody UserCreateRequest request) {
        UserSummary created = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}