package cl.toysescolar.backend.repositories;

import cl.toysescolar.backend.models.Order;
import cl.toysescolar.backend.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
    List<Order> findAllByOrderByDateDesc();
}