package uz.pdp.vehicle_service.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import uz.pdp.vehicle_service.entity.ServiceOrder;
import uz.pdp.vehicle_service.entity.ServiceOrderStatus;

public interface ServiceOrderRepository extends JpaRepository<ServiceOrder, Long> {

    List<ServiceOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<ServiceOrder> findByStatusOrderByCreatedAtDesc(ServiceOrderStatus status);

    List<ServiceOrder> findAllByOrderByCreatedAtDesc();

    long countByStatus(ServiceOrderStatus status);

    // Revenue calculation — sum of paid invoice amounts
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Invoice i WHERE i.status = 'PAID'")
    BigDecimal getTotalRevenue();

    // Last 5 orders — Spring Data method naming (no JPQL LIMIT needed)
    List<ServiceOrder> findTop5ByOrderByCreatedAtDesc();
}
