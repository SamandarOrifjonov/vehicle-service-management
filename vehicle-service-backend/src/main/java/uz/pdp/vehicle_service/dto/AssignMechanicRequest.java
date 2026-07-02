package uz.pdp.vehicle_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignMechanicRequest {
    @NotNull(message = "Mechanic ID is required")
    private Long mechanicId;
}
