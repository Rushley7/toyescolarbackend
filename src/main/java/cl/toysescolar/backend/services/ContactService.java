package cl.toysescolar.backend.services;

import cl.toysescolar.backend.dto.ContactRequest;
import cl.toysescolar.backend.models.Contact;

public interface ContactService {
    Contact save(ContactRequest request);
}