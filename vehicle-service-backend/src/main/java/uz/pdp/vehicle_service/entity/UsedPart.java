package uz.pdp.vehicle_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "used_parts")
@Getter
@Setter
public class UsedPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_order_id")
    @JsonIgnoreProperties({"customer", "vehicle", "serviceType", "hibernateLazyInitializer"})
    private ServiceOrder serviceOrder;

    private String partName;
    private Integer quantity;
    private BigDecimal unitPrice;
}
