package com.jsp.qeats.OrderModule.Controller;

import com.jsp.qeats.OrderModule.Dto.OrderRequest;
import com.jsp.qeats.OrderModule.Dto.OrderResponse;
import com.jsp.qeats.OrderModule.Dto.OrderStatusUpdateRequest;
import com.jsp.qeats.OrderModule.Service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/lets-eat/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Order Management", description = "APIs for managing orders")
public class OrderController {

    private final OrderService orderService;

    /**
     * Place a new order from user's cart
     */
    @Operation(description = "Place a new order from the user's cart. Converts cart items to order items, calculates tax, delivery charges, and processes payment.")
    @ApiResponse(description = "Order placed successfully", responseCode = "201")
    @ApiResponse(description = "Bad request - Invalid data", responseCode = "400")
    @ApiResponse(description = "User or Restaurant not found", responseCode = "404")
    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.placeOrder(orderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderResponse);
    }

    /**
     * Get order by ID
     */
    @Operation(description = "Retrieve order details by order ID")
    @ApiResponse(description = "Order retrieved successfully", responseCode = "200")
    @ApiResponse(description = "Order not found", responseCode = "404")
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long orderId) {
        OrderResponse orderResponse = orderService.getOrderById(orderId);
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Get all orders for a specific user
     */
    @Operation(description = "Retrieve all orders placed by a specific user")
    @ApiResponse(description = "Orders retrieved successfully", responseCode = "200")
    @ApiResponse(description = "User not found or no orders found", responseCode = "404")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get all orders for a specific restaurant
     */
    @Operation(description = "Retrieve all orders for a specific restaurant")
    @ApiResponse(description = "Orders retrieved successfully", responseCode = "200")
    @ApiResponse(description = "Restaurant not found or no orders found", responseCode = "404")
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByRestaurantId(@PathVariable Long restaurantId) {
        List<OrderResponse> orders = orderService.getOrdersByRestaurantId(restaurantId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Update order status
     */
    @Operation(description = "Update the status of an order. Valid transitions: PENDING -> CONFIRMED/CANCELLED, CONFIRMED -> PREPARING/CANCELLED, PREPARING -> READY_FOR_PICKUP, READY_FOR_PICKUP -> ON_THE_WAY, ON_THE_WAY -> DELIVERED")
    @ApiResponse(description = "Order status updated successfully", responseCode = "200")
    @ApiResponse(description = "Invalid status transition", responseCode = "400")
    @ApiResponse(description = "Order not found", responseCode = "404")
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody OrderStatusUpdateRequest statusUpdateRequest) {
        OrderResponse orderResponse = orderService.updateOrderStatus(orderId, statusUpdateRequest.getStatus());
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Cancel order
     */
    @Operation(description = "Cancel an order. Only orders in PENDING or CONFIRMED status can be cancelled. Refunds are processed for completed payments.")
    @ApiResponse(description = "Order cancelled successfully", responseCode = "200")
    @ApiResponse(description = "Cannot cancel order with current status", responseCode = "400")
    @ApiResponse(description = "Order not found", responseCode = "404")
    @DeleteMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long orderId) {
        OrderResponse orderResponse = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(orderResponse);
    }

    /**
     * Get all orders (Admin only)
     */
    @Operation(description = "Retrieve all orders in the system (Admin functionality)")
    @ApiResponse(description = "All orders retrieved successfully", responseCode = "200")
    @ApiResponse(description = "No orders found", responseCode = "404")
    @GetMapping("/admin/all")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    /**
     * Calculate total amount for cart
     */
    @Operation(description = "Calculate the total order amount including tax, delivery charges, and discounts for a user's cart")
    @ApiResponse(description = "Total amount calculated successfully", responseCode = "200")
    @ApiResponse(description = "Cart not found or is empty", responseCode = "404")
    @GetMapping("/calculate-total/{userId}")
    public ResponseEntity<Map<String, Object>> calculateTotalAmount(@PathVariable Long userId) {
        Double totalAmount = orderService.calculateTotalAmount(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalAmount", totalAmount);
        response.put("message", "Total amount calculated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Get order summary
     */
    @Operation(description = "Get a summary of orders grouped by status")
    @ApiResponse(description = "Order summary retrieved successfully", responseCode = "200")
    @GetMapping("/summary/all")
    public ResponseEntity<Map<String, Object>> getOrderSummary() {
        List<OrderResponse> allOrders = orderService.getAllOrders();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalOrders", allOrders.size());
        summary.put("pendingOrders", allOrders.stream().filter(o -> "PENDING".equals(o.getStatus())).count());
        summary.put("confirmedOrders", allOrders.stream().filter(o -> "CONFIRMED".equals(o.getStatus())).count());
        summary.put("preparingOrders", allOrders.stream().filter(o -> "PREPARING".equals(o.getStatus())).count());
        summary.put("deliveredOrders", allOrders.stream().filter(o -> "DELIVERED".equals(o.getStatus())).count());
        summary.put("cancelledOrders", allOrders.stream().filter(o -> "CANCELLED".equals(o.getStatus())).count());

        return ResponseEntity.ok(summary);
    }

    /**
     * Get user order history with pagination info
     */
    @Operation(description = "Get a paginated order history for a specific user")
    @ApiResponse(description = "Order history retrieved successfully", responseCode = "200")
    @ApiResponse(description = "User not found or no orders found", responseCode = "404")
    @GetMapping("/history/{userId}")
    public ResponseEntity<Map<String, Object>> getUserOrderHistory(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getOrdersByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalOrders", orders.size());
        response.put("orders", orders);

        return ResponseEntity.ok(response);
    }
}
