package uz.pdp.vehicle_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private Long customerId;
    private String brand;
    private String model;
    private String licensePlate;
    private Integer year;
    private String color;
}
