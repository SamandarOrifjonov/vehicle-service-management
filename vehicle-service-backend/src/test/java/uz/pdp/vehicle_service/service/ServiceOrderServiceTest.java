package uz.pdp.vehicle_service.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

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

/**
 * ServiceOrderService — Unit Test
 *
 * Key business logic tested:
 * 1. Order creation (createOrder)
 * 2. Status transition rules (State Machine)
 * 3. Mechanic assignment
 * 4. Used parts and auto-pricing
 * 5. Invoice generation and payment
 */
@ExtendWith(MockitoExtension.class)
class ServiceOrderServiceTest {

    @Mock private ServiceOrderRepository orderRepo;
    @Mock private UserRepository userRepo;
    @Mock private VehicleRepository vehicleRepo;
    @Mock private ServiceTypeRepository typeRepo;
    @Mock private ServiceOrderAssignmentRepository assignmentRepo;
    @Mock private UsedPartRepository usedPartRepo;
    @Mock private InvoiceRepository invoiceRepo;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private ServiceOrderService orderService;

    // Shared test objects
    private User customer;
    private User mechanic;
    private Vehicle vehicle;
    private ServiceType serviceType;
    private ServiceOrder order;

    @BeforeEach
    void setUp() {
        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("test@example.com");
        customer.setRole(Role.CUSTOMER);
        customer.setActive(true);

        mechanic = new User();
        mechanic.setId(2L);
        mechanic.setFullName("Test Mechanic");
        mechanic.setEmail("mechanic@example.com");
        mechanic.setRole(Role.MECHANIC);
        mechanic.setActive(true);

        vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setBrand("Chevrolet");
        vehicle.setModel("Malibu");
        vehicle.setYear(2022);
        vehicle.setLicensePlate("01A123BC");
        vehicle.setCustomer(customer);

        serviceType = new ServiceType();
        serviceType.setId(1L);
        serviceType.setName("Oil Change");
        serviceType.setBasePrice(new BigDecimal("250000"));
        serviceType.setDefaultMechanic(mechanic);

        order = new ServiceOrder();
        order.setId(1L);
        order.setCustomer(customer);
        order.setVehicle(vehicle);
        order.setServiceType(serviceType);
        order.setStatus(ServiceOrderStatus.PENDING);
        order.setTotalPrice(new BigDecimal("250000"));
    }

    // ═══════════════════════════════════════════════════════════════
    // 1. ORDER CREATION
    // ═══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Order Creation")
    class CreateOrderTests {

        @Test
        @DisplayName("Successfully create an order")
        void createOrder_success() {
            CreateOrderRequest req = new CreateOrderRequest();
            req.setCustomerId(1L);
            req.setVehicleId(1L);
            req.setServiceTypeId(1L);
            req.setScheduledDate(LocalDate.now().plusDays(1));
            req.setDescription("Need an oil change");

            when(userRepo.findById(1L)).thenReturn(Optional.of(customer));
            when(vehicleRepo.findById(1L)).thenReturn(Optional.of(vehicle));
            when(typeRepo.findById(1L)).thenReturn(Optional.of(serviceType));
            when(orderRepo.save(any(ServiceOrder.class))).thenReturn(order);
            when(assignmentRepo.findByServiceOrderId(any())).thenReturn(Optional.empty());

            OrderResponse result = orderService.createOrder(req);

            assertNotNull(result);
            assertEquals(ServiceOrderStatus.PENDING, result.getStatus());
            assertEquals("250000", result.getTotalPrice().toPlainString());
            assertEquals("Test Customer", result.getCustomerName());
            verify(orderRepo).save(any(ServiceOrder.class));
            verify(notificationService).sendStatusChangeNotification(eq(customer), any());
        }

        @Test
        @DisplayName("Create order with non-existent customer — error")
        void createOrder_customerNotFound() {
            CreateOrderRequest req = new CreateOrderRequest();
            req.setCustomerId(999L);
            req.setVehicleId(1L);
            req.setServiceTypeId(1L);

            when(userRepo.findById(999L)).thenReturn(Optional.empty());

            assertThrows(NoSuchElementException.class,
                    () -> orderService.createOrder(req));
        }

        @Test
        @DisplayName("Create order with another customer's vehicle — error")
        void createOrder_vehicleBelongsToDifferentCustomer() {
            User otherCustomer = new User();
            otherCustomer.setId(99L);
            vehicle.setCustomer(otherCustomer);

            CreateOrderRequest req = new CreateOrderRequest();
            req.setCustomerId(1L);
            req.setVehicleId(1L);
            req.setServiceTypeId(1L);

            when(userRepo.findById(1L)).thenReturn(Optional.of(customer));
            when(vehicleRepo.findById(1L)).thenReturn(Optional.of(vehicle));
            when(typeRepo.findById(1L)).thenReturn(Optional.of(serviceType));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(req));
            assertTrue(ex.getMessage().contains("does not belong"));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // 2. STATE MACHINE — STATUS TRANSITIONS
    // ═══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("State Machine — Status Transitions")
    class StatusTransitionTests {

        @Test
        @DisplayName("PENDING → APPROVED (mechanic assigned)")
        void pending_to_approved_success() {
            order.setStatus(ServiceOrderStatus.PENDING);

            // Assignment must have a mechanic populated
            ServiceOrderAssignment assignment = new ServiceOrderAssignment();
            assignment.setServiceOrder(order);
            assignment.setMechanic(mechanic);

            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.of(assignment));
            when(orderRepo.save(any())).thenReturn(order);

            OrderResponse result = orderService.updateStatus(1L, ServiceOrderStatus.APPROVED);

            assertEquals(ServiceOrderStatus.APPROVED, order.getStatus());
        }

        @Test
        @DisplayName("PENDING → APPROVED (no mechanic) — error")
        void pending_to_approved_noMechanic_throws() {
            order.setStatus(ServiceOrderStatus.PENDING);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> orderService.updateStatus(1L, ServiceOrderStatus.APPROVED));
            assertTrue(ex.getMessage().contains("mechanic must be assigned"));
        }

        @Test
        @DisplayName("APPROVED → IN_PROGRESS")
        void approved_to_inProgress() {
            order.setStatus(ServiceOrderStatus.APPROVED);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepo.save(any())).thenReturn(order);

            orderService.updateStatus(1L, ServiceOrderStatus.IN_PROGRESS);

            assertEquals(ServiceOrderStatus.IN_PROGRESS, order.getStatus());
        }

        @Test
        @DisplayName("IN_PROGRESS → COMPLETED (completedAt is set)")
        void inProgress_to_completed() {
            order.setStatus(ServiceOrderStatus.IN_PROGRESS);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepo.save(any())).thenReturn(order);

            orderService.updateStatus(1L, ServiceOrderStatus.COMPLETED);

            assertEquals(ServiceOrderStatus.COMPLETED, order.getStatus());
            assertNotNull(order.getCompletedAt());
        }

        @Test
        @DisplayName("PENDING → CANCELLED (allowed from any active state)")
        void pending_to_cancelled() {
            order.setStatus(ServiceOrderStatus.PENDING);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepo.save(any())).thenReturn(order);

            orderService.updateStatus(1L, ServiceOrderStatus.CANCELLED);

            assertEquals(ServiceOrderStatus.CANCELLED, order.getStatus());
        }

        @Test
        @DisplayName("COMPLETED → any status — ERROR (final state)")
        void completed_cannot_transition() {
            order.setStatus(ServiceOrderStatus.COMPLETED);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            assertThrows(IllegalStateException.class,
                    () -> orderService.updateStatus(1L, ServiceOrderStatus.IN_PROGRESS));
        }

        @Test
        @DisplayName("CANCELLED → any status — ERROR (final state)")
        void cancelled_cannot_transition() {
            order.setStatus(ServiceOrderStatus.CANCELLED);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            assertThrows(IllegalStateException.class,
                    () -> orderService.updateStatus(1L, ServiceOrderStatus.PENDING));
        }

        @Test
        @DisplayName("PENDING → IN_PROGRESS (skipping order) — ERROR")
        void pending_to_inProgress_invalid() {
            order.setStatus(ServiceOrderStatus.PENDING);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            assertThrows(IllegalStateException.class,
                    () -> orderService.updateStatus(1L, ServiceOrderStatus.IN_PROGRESS));
        }

        @Test
        @DisplayName("PENDING → COMPLETED (skipping order) — ERROR")
        void pending_to_completed_invalid() {
            order.setStatus(ServiceOrderStatus.PENDING);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            assertThrows(IllegalStateException.class,
                    () -> orderService.updateStatus(1L, ServiceOrderStatus.COMPLETED));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // 3. MECHANIC ASSIGNMENT
    // ═══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Mechanic Assignment")
    class AssignMechanicTests {

        @Test
        @DisplayName("Successfully assign a mechanic")
        void assignMechanic_success() {
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(userRepo.findById(2L)).thenReturn(Optional.of(mechanic));
            when(assignmentRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());
            when(assignmentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ServiceOrderAssignment result = orderService.assignMechanic(1L, 2L);

            assertNotNull(result);
            assertEquals(mechanic, result.getMechanic());
            assertEquals(order, result.getServiceOrder());
            assertNotNull(result.getAssignedAt());
        }

        @Test
        @DisplayName("Assign non-mechanic user — error")
        void assignMechanic_notMechanic_throws() {
            User admin = new User();
            admin.setId(3L);
            admin.setRole(Role.ADMIN);

            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(userRepo.findById(3L)).thenReturn(Optional.of(admin));

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> orderService.assignMechanic(1L, 3L));
            assertTrue(ex.getMessage().contains("not a mechanic"));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // 4. USED PARTS AND AUTO-PRICING
    // ═══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Used Parts and Auto-Pricing")
    class UsedPartTests {

        @Test
        @DisplayName("Add part to IN_PROGRESS order — price updated")
        void addUsedPart_success_priceUpdated() {
            order.setStatus(ServiceOrderStatus.IN_PROGRESS);
            order.setTotalPrice(new BigDecimal("250000"));

            AddUsedPartRequest req = new AddUsedPartRequest();
            req.setOrderId(1L);
            req.setPartName("Oil Filter");
            req.setQuantity(2);
            req.setUnitPrice(new BigDecimal("50000"));

            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(usedPartRepo.save(any(UsedPart.class))).thenAnswer(inv -> inv.getArgument(0));
            when(orderRepo.save(any())).thenReturn(order);

            UsedPart result = orderService.addUsedPart(req);

            assertEquals("Oil Filter", result.getPartName());
            assertEquals(2, result.getQuantity());
            // 250000 + (50000 * 2) = 350000
            assertEquals(new BigDecimal("350000"), order.getTotalPrice());
        }

        @Test
        @DisplayName("Add part to PENDING order — ERROR")
        void addUsedPart_notInProgress_throws() {
            order.setStatus(ServiceOrderStatus.PENDING);

            AddUsedPartRequest req = new AddUsedPartRequest();
            req.setOrderId(1L);
            req.setPartName("Filter");
            req.setQuantity(1);
            req.setUnitPrice(new BigDecimal("30000"));

            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> orderService.addUsedPart(req));
            assertTrue(ex.getMessage().contains("IN_PROGRESS"));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // 5. INVOICE
    // ═══════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("Invoice Generation and Payment")
    class InvoiceTests {

        @Test
        @DisplayName("Generate invoice for COMPLETED order")
        void generateInvoice_success() {
            order.setStatus(ServiceOrderStatus.COMPLETED);
            order.setTotalPrice(new BigDecimal("350000"));

            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(invoiceRepo.findByServiceOrderId(1L)).thenReturn(Optional.empty());
            when(invoiceRepo.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

            Invoice result = orderService.generateInvoice(1L);

            assertEquals("INV-00001", result.getInvoiceNumber());
            assertEquals(new BigDecimal("350000"), result.getAmount());
            assertEquals(InvoiceStatus.UNPAID, result.getStatus());
            assertNotNull(result.getCreatedAt());
        }

        @Test
        @DisplayName("Generate invoice for non-COMPLETED order — ERROR")
        void generateInvoice_notCompleted_throws() {
            order.setStatus(ServiceOrderStatus.IN_PROGRESS);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));

            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> orderService.generateInvoice(1L));
            assertTrue(ex.getMessage().contains("COMPLETED"));
        }

        @Test
        @DisplayName("Generate duplicate invoice — ERROR")
        void generateInvoice_alreadyExists_throws() {
            order.setStatus(ServiceOrderStatus.COMPLETED);
            when(orderRepo.findById(1L)).thenReturn(Optional.of(order));
            when(invoiceRepo.findByServiceOrderId(1L)).thenReturn(Optional.of(new Invoice()));

            assertThrows(IllegalStateException.class,
                    () -> orderService.generateInvoice(1L));
        }

        @Test
        @DisplayName("Pay invoice successfully")
        void payInvoice_success() {
            Invoice invoice = new Invoice();
            invoice.setId(1L);
            invoice.setStatus(InvoiceStatus.UNPAID);

            when(invoiceRepo.findById(1L)).thenReturn(Optional.of(invoice));
            when(invoiceRepo.save(any())).thenReturn(invoice);

            Invoice result = orderService.payInvoice(1L);

            assertEquals(InvoiceStatus.PAID, result.getStatus());
        }

        @Test
        @DisplayName("Pay already paid invoice — ERROR")
        void payInvoice_alreadyPaid_throws() {
            Invoice invoice = new Invoice();
            invoice.setId(1L);
            invoice.setStatus(InvoiceStatus.PAID);

            when(invoiceRepo.findById(1L)).thenReturn(Optional.of(invoice));

            assertThrows(IllegalStateException.class,
                    () -> orderService.payInvoice(1L));
        }
    }
}
