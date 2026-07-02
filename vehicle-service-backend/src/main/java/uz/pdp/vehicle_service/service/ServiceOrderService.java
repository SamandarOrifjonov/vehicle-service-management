package uz.pdp.vehicle_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import uz.pdp.vehicle_service.dto.AddUsedPartRequest;
import uz.pdp.vehicle_service.dto.CreateOrderRequest;
import uz.pdp.vehicle_service.dto.OrderResponse;
import uz.pdp.vehicle_service.entity.Invoice;
import uz.pdp.vehicle_service.entity.InvoiceStatus;
import uz.pdp.vehicle_service.entity.Role;
import uz.pdp.vehicle_service.entity.ServiceOrder;
import uz.pdp.vehicle_service.entity.ServiceOrderAssignment;
import uz.pdp.vehicle_service.entity.ServiceOrderStatus;
import uz.pdp.vehicle_service.entity.ServiceType;
import uz.pdp.vehicle_service.entity.UsedPart;
import uz.pdp.vehicle_service.entity.User;
import uz.pdp.vehicle_service.entity.Vehicle;
import uz.pdp.vehicle_service.repository.InvoiceRepository;
import uz.pdp.vehicle_service.repository.ServiceOrderAssignmentRepository;
import uz.pdp.vehicle_service.repository.ServiceOrderRepository;
import uz.pdp.vehicle_service.repository.ServiceTypeRepository;
import uz.pdp.vehicle_service.repository.UsedPartRepository;
import uz.pdp.vehicle_service.repository.UserRepository;
import uz.pdp.vehicle_service.repository.VehicleRepository;

@Service
@RequiredArgsConstructor
public class ServiceOrderService {

    private final ServiceOrderRepository orderRepo;
    private final UserRepository userRepo;
    private final VehicleRepository vehicleRepo;
    private final ServiceTypeRepository typeRepo;
    private final ServiceOrderAssignmentRepository assignmentRepo;
    private final UsedPartRepository usedPartRepo;
    private final InvoiceRepository invoiceRepo;
    private final NotificationService notificationService;

    // ===== MAPPER (single order) =====
    public OrderResponse toResponse(ServiceOrder o) {
        ServiceOrderAssignment assignment = assignmentRepo
                .findByServiceOrderId(o.getId()).orElse(null);
        return buildResponse(o, assignment);
    }

    // ===== LIST MAPPER (no N+1 — batch load) =====
    private List<OrderResponse> toResponseList(List<ServiceOrder> orders) {
        if (orders.isEmpty()) return List.of();

        // Load all assignments in a single query for batch processing
        Set<Long> orderIds = orders.stream()
                .map(ServiceOrder::getId)
                .collect(Collectors.toSet());
        Map<Long, ServiceOrderAssignment> assignmentMap = assignmentRepo
                .findByServiceOrderIdIn(orderIds)
                .stream()
                .collect(Collectors.toMap(
                        a -> a.getServiceOrder().getId(),
                        a -> a
                ));

        return orders.stream()
                .map(o -> buildResponse(o, assignmentMap.get(o.getId())))
                .toList();
    }

    private OrderResponse buildResponse(ServiceOrder o, ServiceOrderAssignment assignment) {
        return OrderResponse.builder()
                .id(o.getId())
                .customerId(o.getCustomer().getId())
                .customerName(o.getCustomer().getFullName())
                .customerEmail(o.getCustomer().getEmail())
                .vehicleId(o.getVehicle().getId())
                .vehicleBrand(o.getVehicle().getBrand())
                .vehicleModel(o.getVehicle().getModel())
                .vehicleLicensePlate(o.getVehicle().getLicensePlate())
                .serviceTypeId(o.getServiceType().getId())
                .serviceTypeName(o.getServiceType().getName())
                .suggestedMechanicId(
                        o.getServiceType().getDefaultMechanic() != null
                                ? o.getServiceType().getDefaultMechanic().getId() : null)
                .suggestedMechanicName(
                        o.getServiceType().getDefaultMechanic() != null
                                ? o.getServiceType().getDefaultMechanic().getFullName() : null)
                .mechanicId(assignment != null ? assignment.getMechanic().getId() : null)
                .mechanicName(assignment != null ? assignment.getMechanic().getFullName() : null)
                .status(o.getStatus())
                .description(o.getDescription())
                .totalPrice(o.getTotalPrice())
                .scheduledDate(o.getScheduledDate())
                .createdAt(o.getCreatedAt())
                .completedAt(o.getCompletedAt())
                .build();
    }

    // ===== CREATE =====
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req) {
        User customer = userRepo.findById(req.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Customer not found, ID: " + req.getCustomerId()));
        Vehicle vehicle = vehicleRepo.findById(req.getVehicleId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Vehicle not found, ID: " + req.getVehicleId()));
        ServiceType type = typeRepo.findById(req.getServiceTypeId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Service type not found, ID: " + req.getServiceTypeId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException(
                    "This vehicle does not belong to the selected customer");
        }

        ServiceOrder order = new ServiceOrder();
        order.setCustomer(customer);
        order.setVehicle(vehicle);
        order.setServiceType(type);
        order.setStatus(ServiceOrderStatus.PENDING);
        order.setDescription(req.getDescription());
        order.setScheduledDate(req.getScheduledDate());
        order.setTotalPrice(type.getBasePrice());
        order.setCreatedAt(LocalDateTime.now());

        ServiceOrder saved = orderRepo.save(order);
        notificationService.sendStatusChangeNotification(customer, saved);
        return toResponse(saved);
    }

    // ===== READ (with batch load) =====
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return toResponseList(orderRepo.findAllByOrderByCreatedAtDesc());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(ServiceOrderStatus status) {
        return toResponseList(orderRepo.findByStatusOrderByCreatedAtDesc(status));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        return toResponseList(orderRepo.findByCustomerIdOrderByCreatedAtDesc(customerId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForMechanic(Long mechanicId) {
        List<ServiceOrder> orders = assignmentRepo.findByMechanicId(mechanicId)
                .stream()
                .map(ServiceOrderAssignment::getServiceOrder)
                .toList();
        return toResponseList(orders);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return toResponse(findOrder(id));
    }

    // ===== UPDATE STATUS (STATE MACHINE) =====
    @Transactional
    public OrderResponse updateStatus(Long orderId, ServiceOrderStatus newStatus) {
        ServiceOrder order = findOrder(orderId);
        validateTransition(order.getStatus(), newStatus);

        // A mechanic MUST be assigned before approving the order
        if (newStatus == ServiceOrderStatus.APPROVED) {
            boolean hasMechanic = assignmentRepo.findByServiceOrderId(orderId).isPresent();
            if (!hasMechanic) {
                throw new IllegalStateException(
                        "A mechanic must be assigned before approving the order");
            }
        }

        order.setStatus(newStatus);
        if (newStatus == ServiceOrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }
        ServiceOrder saved = orderRepo.save(order);
        notificationService.sendStatusChangeNotification(order.getCustomer(), saved);
        return toResponse(saved);
    }

    /**
     * Status transition rules — State Machine:
     *
     *   PENDING ──► APPROVED ──► IN_PROGRESS ──► COMPLETED
     *      │            │              │
     *      └────────────┴──────────────┴──► CANCELLED
     */
    private void validateTransition(ServiceOrderStatus current, ServiceOrderStatus next) {
        boolean valid = switch (current) {
            case PENDING     -> next == ServiceOrderStatus.APPROVED
                             || next == ServiceOrderStatus.CANCELLED;
            case APPROVED    -> next == ServiceOrderStatus.IN_PROGRESS
                             || next == ServiceOrderStatus.CANCELLED;
            case IN_PROGRESS -> next == ServiceOrderStatus.COMPLETED
                             || next == ServiceOrderStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!valid) {
            throw new IllegalStateException(
                    "Cannot transition from " + current + " to " + next + ". " +
                    "Allowed transitions: " + getAllowedTransitions(current));
        }
    }

    private String getAllowedTransitions(ServiceOrderStatus current) {
        return switch (current) {
            case PENDING     -> "APPROVED, CANCELLED";
            case APPROVED    -> "IN_PROGRESS, CANCELLED";
            case IN_PROGRESS -> "COMPLETED, CANCELLED";
            case COMPLETED   -> "none (final state)";
            case CANCELLED   -> "none (final state)";
        };
    }

    // ===== ASSIGN MECHANIC =====
    @Transactional
    public ServiceOrderAssignment assignMechanic(Long orderId, Long mechanicId) {
        ServiceOrder order = findOrder(orderId);
        User mechanic = userRepo.findById(mechanicId)
                .orElseThrow(() -> new NoSuchElementException(
                        "User not found, ID: " + mechanicId));
        if (mechanic.getRole() != Role.MECHANIC) {
            throw new IllegalArgumentException(
                    "Selected user is not a mechanic. Role: " + mechanic.getRole());
        }
        ServiceOrderAssignment assignment = assignmentRepo
                .findByServiceOrderId(orderId)
                .orElse(new ServiceOrderAssignment());
        assignment.setServiceOrder(order);
        assignment.setMechanic(mechanic);
        assignment.setAssignedAt(LocalDateTime.now());
        return assignmentRepo.save(assignment);
    }

    // ===== USED PARTS =====
    @Transactional
    public UsedPart addUsedPart(AddUsedPartRequest req) {
        ServiceOrder order = findOrder(req.getOrderId());
        if (order.getStatus() != ServiceOrderStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Parts can only be added to orders with IN_PROGRESS status. " +
                    "Current status: " + order.getStatus());
        }
        UsedPart part = new UsedPart();
        part.setServiceOrder(order);
        part.setPartName(req.getPartName());
        part.setQuantity(req.getQuantity());
        part.setUnitPrice(req.getUnitPrice());
        UsedPart saved = usedPartRepo.save(part);

        // Auto-update total price
        BigDecimal partTotal = req.getUnitPrice()
                .multiply(BigDecimal.valueOf(req.getQuantity()));
        order.setTotalPrice((order.getTotalPrice() != null
                ? order.getTotalPrice() : BigDecimal.ZERO).add(partTotal));
        orderRepo.save(order);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<UsedPart> getPartsByOrder(Long orderId) {
        return usedPartRepo.findByServiceOrderId(orderId);
    }

    // ===== INVOICE =====
    @Transactional
    public Invoice generateInvoice(Long orderId) {
        ServiceOrder order = findOrder(orderId);
        if (order.getStatus() != ServiceOrderStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Invoice can only be generated for COMPLETED orders. " +
                    "Current status: " + order.getStatus());
        }
        if (invoiceRepo.findByServiceOrderId(orderId).isPresent()) {
            throw new IllegalStateException(
                    "Invoice already exists for order #" + orderId);
        }
        Invoice invoice = new Invoice();
        invoice.setServiceOrder(order);
        invoice.setInvoiceNumber("INV-" + String.format("%05d", order.getId()));
        invoice.setAmount(order.getTotalPrice());
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setStatus(InvoiceStatus.UNPAID);
        return invoiceRepo.save(invoice);
    }

    @Transactional
    public Invoice payInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepo.findById(invoiceId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Invoice not found, ID: " + invoiceId));
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("This invoice has already been paid");
        }
        invoice.setStatus(InvoiceStatus.PAID);
        return invoiceRepo.save(invoice);
    }

    private ServiceOrder findOrder(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Order not found, ID: " + id));
    }
}
