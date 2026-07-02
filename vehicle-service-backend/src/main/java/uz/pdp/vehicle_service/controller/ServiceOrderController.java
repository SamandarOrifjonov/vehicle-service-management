package uz.pdp.vehicle_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.pdp.vehicle_service.dto.AddUsedPartRequest;
import uz.pdp.vehicle_service.dto.AssignMechanicRequest;
import uz.pdp.vehicle_service.dto.CreateOrderRequest;
import uz.pdp.vehicle_service.dto.OrderResponse;
import uz.pdp.vehicle_service.entity.*;
import uz.pdp.vehicle_service.service.ServiceOrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class ServiceOrderController {

    private final ServiceOrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(req));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> getAll(@RequestParam(required = false) ServiceOrderStatus status) {
        return status == null
                ? orderService.getAllOrders()
                : orderService.getOrdersByStatus(status);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MECHANIC', 'CUSTOMER')")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public List<OrderResponse> getByCustomer(@PathVariable Long customerId) {
        return orderService.getOrdersByCustomer(customerId);
    }

    @GetMapping("/mechanic/{mechanicId}")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    public List<OrderResponse> getForMechanic(@PathVariable Long mechanicId) {
        return orderService.getOrdersForMechanic(mechanicId);
    }

    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MECHANIC')")
    public OrderResponse updateStatus(@PathVariable Long orderId,
                                      @RequestParam ServiceOrderStatus status) {
        return orderService.updateStatus(orderId, status);
    }

    @PostMapping("/{orderId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ServiceOrderAssignment assignMechanic(@PathVariable Long orderId,
                                                 @Valid @RequestBody AssignMechanicRequest req) {
        return orderService.assignMechanic(orderId, req.getMechanicId());
    }

    @PostMapping("/parts")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    public ResponseEntity<UsedPart> addPart(@Valid @RequestBody AddUsedPartRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.addUsedPart(req));
    }

    @GetMapping("/{orderId}/parts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MECHANIC', 'CUSTOMER')")
    public List<UsedPart> getParts(@PathVariable Long orderId) {
        return orderService.getPartsByOrder(orderId);
    }

    @PostMapping("/{orderId}/invoice")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Invoice> generateInvoice(@PathVariable Long orderId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.generateInvoice(orderId));
    }

    @PutMapping("/invoices/{invoiceId}/pay")
    @PreAuthorize("hasRole('ADMIN')")
    public Invoice payInvoice(@PathVariable Long invoiceId) {
        return orderService.payInvoice(invoiceId);
    }
}
