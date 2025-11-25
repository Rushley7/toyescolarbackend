package cl.toysescolar.backend.controllers;

import cl.toysescolar.backend.dto.OrderCreateRequest;
import cl.toysescolar.backend.dto.OrderStatusUpdateRequest;
import cl.toysescolar.backend.models.Order;
import cl.toysescolar.backend.models.User;
import cl.toysescolar.backend.repositories.UserRepository;
import cl.toysescolar.backend.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Crear pedido")
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderCreateRequest request, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(orderService.createOrder(user, request.getItems()));
    }

    @Operation(summary = "Ver mis pedidos")
    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> myOrders(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(orderService.myOrders(user));
    }

    @Operation(summary = "Resumen de mis pedidos")
    @GetMapping("/my-orders/summary")
    public ResponseEntity<List<java.util.Map<String, Object>>> myOrdersSummary(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        List<Order> orders = orderService.myOrders(user);
        List<java.util.Map<String, Object>> out = orders.stream().map(o -> {
            String st;
            switch (o.getStatus()) {
                case PENDING -> st = "pendiente";
                case REJECTED -> st = "rechazado";
                case ACCEPTED -> st = "pagado";
                default -> st = o.getStatus().name().toLowerCase();
            }
            java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", o.getId());
            m.put("status", st);
            return m;
        }).toList();
        return ResponseEntity.ok(out);
    }

    @Operation(summary = "Ver todos los pedidos")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Order>> allOrders() {
        return ResponseEntity.ok(orderService.allOrders());
    }

    @Operation(summary = "Detalle de pedido")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @Operation(summary = "Cambiar estado del pedido")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(id, request.getStatus()));
    }
}