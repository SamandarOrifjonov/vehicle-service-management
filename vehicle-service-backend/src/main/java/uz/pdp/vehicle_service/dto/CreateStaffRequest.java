package uz.pdp.vehicle_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import uz.pdp.vehicle_service.entity.Role;

/** Used by ADMIN to create a MECHANIC */
@Data
public class CreateStaffRequest {
    @NotBlank
    private String fullName;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 6)
    private String password;

    @NotNull
    private Role role; // MECHANIC only
}
