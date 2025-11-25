package cl.toysescolar.backend.dto;

import cl.toysescolar.backend.models.Role;
import lombok.Data;

@Data
public class UserRoleUpdateRequest {
    private Role role;
}