package cl.toysescolar.backend.dto;

import cl.toysescolar.backend.models.OrderStatus;
import lombok.Data;

@Data
public class OrderStatusUpdateRequest {
    private OrderStatus status;
}