package cl.toysescolar.backend.dto;

import cl.toysescolar.backend.models.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSummary {
    private Long id;
    private String name;
    private String email;
    private String rut;
    private Role role;
    private boolean blocked;
}