//package com.flashsale.inventory_booking_service;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import com.flashsale.inventory_booking_service.dtos.BookingDTOs;
//import com.flashsale.inventory_booking_service.dtos.OrderDTOs;
//import com.flashsale.inventory_booking_service.entity.*;
//import com.flashsale.inventory_booking_service.enums.BookingStatus;
//import com.flashsale.inventory_booking_service.repository.*;
//import com.flashsale.inventory_booking_service.services.BookingService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.http.MediaType;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//class BookingAndOrderIntegrationTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private ProductRepository productRepository;
//
//    @Autowired
//    private InventoryRepository inventoryRepository;
//
//    @Autowired
//    private BookingRepository bookingRepository;
//
//    @Autowired
//    private OrderRepository orderRepository;
//
//    @Autowired
//    private BookingService bookingService;
//
//    @MockitoBean
//    private JavaMailSender javaMailSender; // Mock mail sender to avoid sending real emails
//
//    private Product testProduct;
//    private final UUID testUserId = UUID.fromString("5098153a-fd2e-42d5-8948-ae6b82452d05");
//
//    @BeforeEach
//    void setUp() {
//        orderRepository.deleteAll();
//        bookingRepository.deleteAll();
//        inventoryRepository.deleteAll();
//        productRepository.deleteAll();
//
//        // 1. Setup initial Product and Inventory
//        testProduct = Product.builder()
//                .name("Limited Edition Laptop")
//                .description("High performance gaming laptop")
//                .price(new BigDecimal("1200.00"))
//                .build();
//        testProduct = productRepository.save(testProduct);
//
//        Inventory inventory = Inventory.builder()
//                .product(testProduct)
//                .availableStock(10)
//                .reservedStock(0)
//                .build();
//        inventoryRepository.save(inventory);
//    }
//
//    @Test
//    @WithMockUser(username = "1") // Mocks authenticated userId = 1
//    @DisplayName("Should successfully create a booking and deduct available stock")
//    void testCreateBooking_Success() throws Exception {
//        BookingDTOs.Request request = BookingDTOs.Request.builder()
//                .productId(testProduct.getId())
//                .quantity(2)
//                .build();
//
//        mockMvc.perform(post("/bookings")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.bookingId").exists())
//                .andExpect(jsonPath("$.quantity").value(2))
//                .andExpect(jsonPath("$.status").value("PENDING"));
//
//        // Verify Inventory State
//        Inventory updatedInventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
//        assertEquals(8, updatedInventory.getAvailableStock());
//        assertEquals(2, updatedInventory.getReservedStock());
//    }
//
//    @Test
//    @WithMockUser(username = "1")
//    @DisplayName("Should fail to create booking when requested quantity exceeds available stock")
//    void testCreateBooking_InsufficientStock() throws Exception {
//        BookingDTOs.Request request = BookingDTOs.Request.builder()
//                .productId(testProduct.getId())
//                .quantity(15) // Exceeds 10 available
//                .build();
//
//        mockMvc.perform(post("/bookings")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isConflict())
//                .andExpect(jsonPath("$.message").value("Product is out of stock or requested quantity unavailable."));
//    }
//
//    @Test
//    @WithMockUser(username = "1")
//    @DisplayName("Should checkout a PENDING booking and create a PAID order")
//    void testCheckoutBooking_Success() throws Exception {
//        // 1. Pre-create a Booking
//        Booking booking = Booking.builder()
//                .userId(testUserId)
//                .product(testProduct)
//                .quantity(2)
//                .status(BookingStatus.PENDING)
//                .expiresAt(LocalDateTime.now().plusMinutes(10))
//                .build();
//        booking = bookingRepository.save(booking);
//
//        // Update inventory reserved stock to reflect the booking
//        Inventory inventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
//        inventory.setAvailableStock(8);
//        inventory.setReservedStock(2);
//        inventoryRepository.save(inventory);
//
//        // 2. Perform Checkout
//        OrderDTOs.CheckoutRequest checkoutRequest = OrderDTOs.CheckoutRequest.builder()
//                .bookingId(booking.getId())
//                .build();
//
//        mockMvc.perform(post("/api/orders/checkout")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(checkoutRequest)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.orderId").exists())
//                .andExpect(jsonPath("$.totalAmount").value(2400.00))
//                .andExpect(jsonPath("$.status").value("PAID"));
//
//        // 3. Verify Database State
//        Booking updatedBooking = bookingRepository.findById(booking.getId()).orElseThrow();
//        assertEquals(BookingStatus.CONFIRMED, updatedBooking.getStatus());
//
//        Inventory finalInventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
//        assertEquals(8, finalInventory.getAvailableStock());
//        assertEquals(0, finalInventory.getReservedStock()); // Permanently sold
//    }
//
//    @Test
//    @WithMockUser(username = "1")
//    @DisplayName("Scheduled task should expire outdated bookings and restore reserved stock")
//    void testBookingExpiration_ScheduledCleanup() {
//        // 1. Create an expired booking manually
//        Booking expiredBooking = Booking.builder()
//                .userId(testUserId)
//                .product(testProduct)
//                .quantity(3)
//                .status(BookingStatus.PENDING)
//                .expiresAt(LocalDateTime.now().minusMinutes(5)) // Expired 5 minutes ago
//                .build();
//        bookingRepository.save(expiredBooking);
//
//        // Adjust inventory
//        Inventory inventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
//        inventory.setAvailableStock(7);
//        inventory.setReservedStock(3);
//        inventoryRepository.save(inventory);
//
//        // 2. Trigger scheduled cleanup manually
//        bookingService.processExpiredBookings();
//
//        // 3. Assert booking status updated to EXPIRED
//        Booking updatedBooking = bookingRepository.findById(expiredBooking.getId()).orElseThrow();
//        assertEquals(BookingStatus.EXPIRED, updatedBooking.getStatus());
//
//        // 4. Assert reserved stock was returned to available stock
//        Inventory restoredInventory = inventoryRepository.findByProductId(testProduct.getId()).orElseThrow();
//        assertEquals(10, restoredInventory.getAvailableStock());
//        assertEquals(0, restoredInventory.getReservedStock());
//    }
//}