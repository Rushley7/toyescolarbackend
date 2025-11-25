package cl.toysescolar.backend.services.impl;

import cl.toysescolar.backend.dto.ContactRequest;
import cl.toysescolar.backend.models.Contact;
import cl.toysescolar.backend.repositories.ContactRepository;
import cl.toysescolar.backend.services.ContactService;
import org.springframework.stereotype.Service;

@Service
public class ContactServiceImpl implements ContactService {
    private final ContactRepository contactRepository;

    public ContactServiceImpl(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Override
    public Contact save(ContactRequest request) {
        Contact c = Contact.builder()
                .email(request.getEmail())
                .name(request.getName())
                .problemType(request.getProblemType())
                .message(request.getMessage())
                .build();
        return contactRepository.save(c);
    }
}