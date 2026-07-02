package uz.pdp.vehicle_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import uz.pdp.vehicle_service.entity.ServiceOrderAssignment;

public interface ServiceOrderAssignmentRepository extends JpaRepository<ServiceOrderAssignment, Long> {

    Optional<ServiceOrderAssignment> findByServiceOrderId(Long orderId);

    List<ServiceOrderAssignment> findByMechanicId(Long mechanicId);

    // Solve N+1 problem: load multiple assignments in a single query
    @Query("SELECT a FROM ServiceOrderAssignment a WHERE a.serviceOrder.id IN :orderIds")
    List<ServiceOrderAssignment> findByServiceOrderIdIn(Set<Long> orderIds);
}
