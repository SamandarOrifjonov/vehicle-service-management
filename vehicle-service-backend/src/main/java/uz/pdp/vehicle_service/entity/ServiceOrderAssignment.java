package uz.pdp.vehicle_service.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "service_order_assignments")
@Getter
@Setter
public class ServiceOrderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_order_id", unique = true)
    @JsonIgnoreProperties({"customer", "vehicle", "serviceType", "hibernateLazyInitializer"})
    private ServiceOrder serviceOrder;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "mechanic_id")
    @JsonIgnoreProperties({
        "password", "active",
        "authorities", "accountNonExpired", "accountNonLocked",
        "credentialsNonExpired", "enabled", "username",
        "hibernateLazyInitializer", "handler"
    })
    private User mechanic;

    private LocalDateTime assignedAt;
}
