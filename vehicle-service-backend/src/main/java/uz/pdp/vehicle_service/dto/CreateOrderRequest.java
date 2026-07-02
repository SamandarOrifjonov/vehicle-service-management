package uz.pdp.vehicle_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateOrderRequest {
    @NotNull
    private Long customerId;

    @NotNull
    private Long vehicleId;

    @NotNull
    private Long serviceTypeId;

    private LocalDate scheduledDate;
    private String description;
}
