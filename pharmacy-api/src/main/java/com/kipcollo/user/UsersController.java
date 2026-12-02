package com.kipcollo.user;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("api/customers")
@RequiredArgsConstructor
@Tag(name = "Customers APIs")
@Validated
public class UsersController {

   private final UserService service;

   @GetMapping
   public ResponseEntity<List<UserResponse>> getAllCustomers(){
      return ResponseEntity.ok(service.getAllCustomers());
   }

   @GetMapping("/{customerId}")
   public ResponseEntity<UserResponse> getCustomer(@PathVariable Integer customerId){
       return ResponseEntity.ok(service.getCustomerById(customerId));
   }

    @GetMapping("/currentCustomer")
    public ResponseEntity<UserResponse> getCurrentCustomer(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername(); // Extract email from token
        UserResponse customer = service.getCustomerByEmail(email);
        return ResponseEntity.ok(customer);
    }

   @GetMapping("exists/{customerId}")
   public ResponseEntity<Boolean> existsById(@PathVariable int customerId){
       return ResponseEntity.ok(service.existsById(customerId));
   }

    @PostMapping
    public ResponseEntity<String> addCustomer(@RequestBody @Valid UserRequest customer) {
       return ResponseEntity.status(HttpStatus.CREATED).body(service.createCustomer(customer));
    }

    @PutMapping
    public ResponseEntity<Void> updateCustomer(@RequestBody @Valid UserRequest customer) {
       service.updateCustomer(customer);
       return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable @NotNull Integer customerId) {
       service.deleteCustomer(customerId);
       return ResponseEntity.ok().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<List<CustomerReportResponse>> getCustomerReport(
            @RequestParam(defaultValue = "week") String period
    ) {
        return ResponseEntity.ok(service.getCustomerReport(period));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<CustomerDashboardResponse> getCustomerDashboard() {
        CustomerDashboardResponse dto = service.getCustomerDashboardMetrics();
        return ResponseEntity.ok(dto);
    }


}
