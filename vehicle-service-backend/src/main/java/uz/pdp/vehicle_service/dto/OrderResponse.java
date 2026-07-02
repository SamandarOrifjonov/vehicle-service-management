package uz.pdp.vehicle_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.vehicle_service.entity.ServiceOrderStatus;

/**
 * Safe response DTO for ServiceOrder.
 * Entity is not returned directly — to prevent exposure of
 * sensitive fields like User.password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;

    // Customer
    private Long customerId;
    private String customerName;
    private String customerEmail;

    // Vehicle
    private Long vehicleId;
    private String vehicleBrand;
    private String vehicleModel;
    private String vehicleLicensePlate;

    // Service type
    private Long serviceTypeId;
    private String serviceTypeName;

    // Assigned mechanic
    private Long mechanicId;
    private String mechanicName;

    // Suggested default mechanic for the service type
    private Long suggestedMechanicId;
    private String suggestedMechanicName;

    // Order details
    private ServiceOrderStatus status;
    private String description;
    private BigDecimal totalPrice;
    private LocalDate scheduledDate;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
