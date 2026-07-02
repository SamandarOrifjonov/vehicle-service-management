package uz.pdp.vehicle_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;   // JWT — frontend stores this and sends with every request
    private Long id;
    private String fullName;
    private String email;
    private String role;
}
