package cl.toysescolar.backend.services;

import cl.toysescolar.backend.dto.LoginRequest;
import cl.toysescolar.backend.dto.RegisterRequest;

public interface AuthService {
    String register(RegisterRequest request);
    String login(LoginRequest request);
}