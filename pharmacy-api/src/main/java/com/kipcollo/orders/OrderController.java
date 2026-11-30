package com.kipcollo.orders;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kipcollo.shipments.ShipmentResponse;

import java.util.List;

@Tag(name = "Order APIs")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderProcessingService processingService;

    @PostMapping
    public ResponseEntity<Integer> createOrder(@RequestBody OrderRequest orderRequest) {
        return ResponseEntity.ok(orderService.createOrder(orderRequest));
    }

    // create order from approved prescriptions
    @PostMapping("/prescription")
    public ResponseEntity<?> createPrescriptionOrder(@RequestParam int prescriptionId) {
        Orders orders = processingService.createPrescriptionOrder(prescriptionId);
        return ResponseEntity.ok("Order created successfully at::" + orders.getCreatedAt());
    }

    // Track order by returning orderLines and their statuses
    @GetMapping("{id}/status")
    public ResponseEntity<?> getOrderStatus(@PathVariable int id) {
        Orders orders = processingService.getOrderStatus(id);

        // Return Detailed order lines statuses for tracking
        return ResponseEntity.ok(orders.getOrderLines());
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> findAll() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/reports/revenue")
    public ResponseEntity<List<RevenueReportResponse>> getRevenueReport(
            @RequestParam(defaultValue = "week") String period) {
        return ResponseEntity.ok(orderService.getRevenueReport(period));
    }

    private final com.kipcollo.reports.ReportService reportPdfService;

    @GetMapping(path = "/reports/revenue.pdf", produces = "application/pdf")
    public ResponseEntity<byte[]> getRevenueReportPdf(@RequestParam(defaultValue = "week") String period) {
        try {
            var rows = orderService.getRevenueReport(period);
            byte[] pdf = reportPdfService.generateRevenuePdf(rows);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=revenue_report.pdf")
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("{orderId}")
    public ResponseEntity<OrderResponse> findById(@PathVariable int orderId) {
        return ResponseEntity.ok(orderService.findById(orderId));
    }

    @PatchMapping("/{orderId}/admin-workflow")
    public ResponseEntity<ShipmentResponse> updateAdminWorkflow(
            @PathVariable Integer orderId,
            @RequestBody OrderAdminUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderAdminWorkflow(orderId, request));
    }
}
