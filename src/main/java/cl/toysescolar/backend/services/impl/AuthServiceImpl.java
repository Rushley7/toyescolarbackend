package cl.toysescolar.backend.services.impl;

import cl.toysescolar.backend.dto.LoginRequest;
import cl.toysescolar.backend.dto.RegisterRequest;
import cl.toysescolar.backend.models.Role;
import cl.toysescolar.backend.models.User;
import cl.toysescolar.backend.repositories.UserRepository;
import cl.toysescolar.backend.services.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import cl.toysescolar.backend.security.JwtService;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public String register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email ya registrado");
        }
        String rut = request.getRut();
        if (rut != null) {
            String trimmed = rut.trim();
            if (!trimmed.isEmpty() && !validRut(trimmed)) {
                throw new RuntimeException("RUT inválido");
            }
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rut(request.getRut())
                .phone(request.getPhone())
                .role(Role.USER)
                .build();
        userRepository.save(user);
        return buildToken(user);
    }

    @Override
    public String login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        return buildToken(user);
    }

    private String buildToken(User user) {
        return jwtService.generateToken(user);
    }

    private String safe(String s) { return s == null ? "" : s; }

    private boolean validRut(String rut) {
        if (rut == null) return false;
        String clean = rut.replace(".", "").replace("-", "");
        if (clean.length() < 2) return false;
        String numberPart = clean.substring(0, clean.length() - 1);
        String dv = clean.substring(clean.length() - 1).toUpperCase();
        try {
            int sum = 0;
            int mul = 2;
            for (int i = numberPart.length() - 1; i >= 0; i--) {
                sum += Character.getNumericValue(numberPart.charAt(i)) * mul;
                mul = (mul == 7) ? 2 : mul + 1;
            }
            int res = 11 - (sum % 11);
            String dvCalc = res == 11 ? "0" : res == 10 ? "K" : String.valueOf(res);
            return dvCalc.equals(dv);
        } catch (Exception e) {
            return false;
        }
    }
}