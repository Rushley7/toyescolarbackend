package cl.toysescolar.backend.dto;

import lombok.Data;

@Data
public class ContactRequest {
    private String email;
    private String name;
    private String problemType;
    private String message;
}