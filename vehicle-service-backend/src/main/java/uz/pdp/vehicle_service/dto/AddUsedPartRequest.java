package uz.pdp.vehicle_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddUsedPartRequest {
    @NotNull
    private Long orderId;

    @NotBlank
    private String partName;

    @NotNull @Positive
    private Integer quantity;

    @NotNull @Positive
    private BigDecimal unitPrice;
}
