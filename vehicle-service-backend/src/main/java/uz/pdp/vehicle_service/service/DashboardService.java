package uz.pdp.vehicle_service.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.OrderResponse;
import uz.pdp.vehicle_service.entity.Role;
import uz.pdp.vehicle_service.entity.ServiceOrderStatus;
import uz.pdp.vehicle_service.repository.InvoiceRepository;
import uz.pdp.vehicle_service.repository.ServiceOrderRepository;
import uz.pdp.vehicle_service.repository.UserRepository;
import uz.pdp.vehicle_service.repository.VehicleRepository;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ServiceOrderRepository orderRepo;
    private final UserRepository userRepo;
    private final VehicleRepository vehicleRepo;
    private final InvoiceRepository invoiceRepo;
    private final ServiceOrderService orderService;

    @Transactional(readOnly = true)
    public Map<String, Object> getStats() {
        // Count by status — using SQL COUNT, no streams
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ServiceOrderStatus s : ServiceOrderStatus.values()) {
            byStatus.put(s.name(), orderRepo.countByStatus(s));
        }

        // Revenue — using JPQL SUM
        BigDecimal totalRevenue = orderRepo.getTotalRevenue();

        // Last 5 orders — as DTOs
        List<OrderResponse> recentOrders = orderRepo.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(orderService::toResponse)
                .toList();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalOrders", orderRepo.count());
        stats.put("ordersByStatus", byStatus);
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalCustomers", userRepo.countByRole(Role.CUSTOMER));
        stats.put("totalVehicles", vehicleRepo.count());
        stats.put("totalInvoices", invoiceRepo.count());
        stats.put("recentOrders", recentOrders);
        return stats;
    }
}
