package cl.toysescolar.backend.services;

import cl.toysescolar.backend.dto.OrderItemRequest;
import cl.toysescolar.backend.models.Order;
import cl.toysescolar.backend.models.OrderStatus;
import cl.toysescolar.backend.models.User;

import java.util.List;

public interface OrderService {
    Order createOrder(User user, List<OrderItemRequest> items);
    List<Order> myOrders(User user);
    List<Order> allOrders();
    Order updateStatus(Long id, OrderStatus status);
    Order getById(Long id);
    List<Order> getOrdersByUserId(Long userId);
    Order getOrderDetails(Long id);
}