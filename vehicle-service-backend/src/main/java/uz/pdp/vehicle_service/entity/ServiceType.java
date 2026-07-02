package uz.pdp.vehicle_service.entity;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "service_types")
@Getter
@Setter
public class ServiceType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Service name must not be blank")
    @Column(unique = true)
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal basePrice;

    // EAGER - always load mechanic together with service type (no lazy session issue)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "default_mechanic_id")
    @JsonIgnoreProperties({
        "password", "active",
        "authorities", "accountNonExpired", "accountNonLocked",
        "credentialsNonExpired", "enabled", "username",
        "hibernateLazyInitializer", "handler"
    })
    private User defaultMechanic;
}
