package cl.toysescolar.backend.controllers;

import cl.toysescolar.backend.dto.LoginRequest;
import cl.toysescolar.backend.dto.RegisterRequest;
import cl.toysescolar.backend.dto.TokenResponse;
import cl.toysescolar.backend.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Registro de usuario")
    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@RequestBody RegisterRequest request) {
        String token = authService.register(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    @Operation(summary = "Login de usuario")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }
}