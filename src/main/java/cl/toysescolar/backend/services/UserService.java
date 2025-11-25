package cl.toysescolar.backend.services;

import cl.toysescolar.backend.dto.UserCreateRequest;
import cl.toysescolar.backend.dto.UserRoleUpdateRequest;
import cl.toysescolar.backend.dto.UserSummary;

import java.util.List;

public interface UserService {
    List<UserSummary> listAll();
    UserSummary getById(Long id);
    UserSummary updateRole(Long id, UserRoleUpdateRequest request);
    UserSummary toggleLock(Long id);
    UserSummary create(UserCreateRequest request);
}