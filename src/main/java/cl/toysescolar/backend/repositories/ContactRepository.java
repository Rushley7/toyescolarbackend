package cl.toysescolar.backend.repositories;

import cl.toysescolar.backend.models.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {
}