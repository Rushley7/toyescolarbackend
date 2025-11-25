package cl.toysescolar.backend.services.impl;

import cl.toysescolar.backend.dto.OrderItemRequest;
import cl.toysescolar.backend.models.*;
import cl.toysescolar.backend.repositories.OrderRepository;
import cl.toysescolar.backend.repositories.ProductRepository;
import cl.toysescolar.backend.repositories.UserRepository;
import cl.toysescolar.backend.services.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Order createOrder(User user, List<OrderItemRequest> items) {
        List<OrderItem> orderItems = new ArrayList<>();
        int total = 0;
        for (OrderItemRequest req : items) {
            Product product = productRepository.findById(req.getProductId()).orElseThrow();
            if (product.getStock() < req.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para " + product.getName());
            }
            product.setStock(product.getStock() - req.getQuantity());
            productRepository.save(product);
            int itemTotal = product.getPrice() * req.getQuantity();
            total += itemTotal;
            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(req.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItems.add(item);
        }
        Order order = Order.builder()
                .date(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .total(total)
                .user(user)
                .items(orderItems)
                .build();
        orderItems.forEach(i -> i.setOrder(order));
        return orderRepository.save(order);
    }

    @Override
    public List<Order> myOrders(User user) {
        return orderRepository.findByUser(user);
    }

    @Override
    public List<Order> allOrders() {
        return orderRepository.findAllByOrderByDateDesc();
    }

    @Override
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Override
    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow();
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        User u = userRepository.findById(userId).orElseThrow();
        return orderRepository.findByUser(u);
    }

    @Override
    public Order getOrderDetails(Long id) {
        return orderRepository.findById(id).orElseThrow();
    }
}