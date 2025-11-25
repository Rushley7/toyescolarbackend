package cl.toysescolar.backend.services.impl;

import cl.toysescolar.backend.dto.UserCreateRequest;
import cl.toysescolar.backend.dto.UserRoleUpdateRequest;
import cl.toysescolar.backend.dto.UserSummary;
import cl.toysescolar.backend.models.User;
import cl.toysescolar.backend.repositories.UserRepository;
import cl.toysescolar.backend.services.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserSummary> listAll() {
        return userRepository.findAll().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    @Override
    public UserSummary getById(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        return toSummary(user);
    }

    @Override
    public UserSummary updateRole(Long id, UserRoleUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow();
        user.setRole(request.getRole());
        userRepository.save(user);
        return toSummary(user);
    }

    @Override
    public UserSummary toggleLock(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setLocked(!user.isLocked());
        userRepository.save(user);
        return toSummary(user);
    }

    @Override
    public UserSummary create(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email ya registrado");
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rut(request.getRut())
                .phone(request.getPhone())
                .role(request.getRole())
                .locked(false)
                .build();
        userRepository.save(user);
        return toSummary(user);
    }

    private UserSummary toSummary(User user) {
        return new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getRut(), user.getRole(), user.isLocked());
    }
}
