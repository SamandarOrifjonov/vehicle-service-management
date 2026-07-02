package uz.pdp.vehicle_service.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ServiceTypeRequest {

    @NotBlank(message = "Service name must not be blank")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal basePrice;

    // Default mechanic responsible for this service — REQUIRED
    @NotNull(message = "Please select the mechanic responsible for this service")
    private Long defaultMechanicId;
}
