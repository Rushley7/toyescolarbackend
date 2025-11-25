package cl.toysescolar.backend.controllers;

import cl.toysescolar.backend.dto.ContactRequest;
import cl.toysescolar.backend.models.Contact;
import cl.toysescolar.backend.services.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contact")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @Operation(summary = "Guardar mensaje de contacto")
    @PostMapping
    public ResponseEntity<Contact> save(@RequestBody ContactRequest request) {
        return ResponseEntity.ok(contactService.save(request));
    }
}