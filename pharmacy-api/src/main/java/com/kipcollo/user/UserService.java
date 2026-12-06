package com.kipcollo.user;

import com.kipcollo.exceptions.BadRequestException;
import com.kipcollo.exceptions.ResourceNotFoundException;
import com.kipcollo.exceptions.UnauthorizedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import io.micrometer.common.util.StringUtils;
import jakarta.transaction.Transactional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UsersRepository repo;
    private final UsersMapper mapper;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String userEmail) throws UsernameNotFoundException {
        return repo.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
    }

    @Cacheable("users")
    public List<UserResponse> getAllCustomers() {
        return repo.findAll()
                .stream()
                .map(mapper::fromCustomer)
                .collect(Collectors.toList());
    }

    public String createCustomer(UserRequest request) {
        repo.save(Objects.requireNonNull(mapper.toCustomer(request)));
        return "Customer Created with ID:: " + request.getCustomerId();
    }

    public UserResponse getCustomerById(Integer customerId) {
        return repo.findById(Objects.requireNonNull(customerId))
                .map(mapper::fromCustomer)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    public void updateCustomer(UserRequest request) {
        var customer = repo.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        mergeCustomer(customer, request);
    }

    public void deleteCustomer(Integer customerId) {
        repo.deleteById(Objects.requireNonNull(customerId));
    }

    public Boolean existsById(int customerId) {
        return repo.findById(customerId)
                .isPresent();
    }

    public UserResponse getCustomerByEmail(String email) {
        return repo.findByEmail(email)
                .map(mapper::fromCustomer)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    public Users getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Unauthenticated request");
        }

        Object principal = authentication.getPrincipal();

        String username;

        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else {
            username = principal.toString();
        }

        return repo.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    public CustomerDashboardResponse getCustomerDashboardMetrics() {
        List<Users> allUsers = repo.findAll();

        long totalCustomers = allUsers.size();
        long activeCustomers = allUsers.stream().filter(u -> !u.getCart().isEmpty()).count();
        long inactiveCustomers = totalCustomers - activeCustomers;

        LocalDateTime today = LocalDateTime.now();
        LocalDateTime startDate = today.minusDays(7); // 7-day trend
        List<DailyNewCustomer> trend = repo.findAllByCreatedDateBetween(startDate, today)
                .stream()
                .collect(Collectors.groupingBy(Users::getCreatedDate, Collectors.counting()))
                .entrySet()
                .stream()
                .map(e -> new DailyNewCustomer(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(DailyNewCustomer::getDate))
                .toList();

        return new CustomerDashboardResponse(totalCustomers, activeCustomers, inactiveCustomers, trend);
    }

     public List<CustomerReportResponse> getCustomerReport(String period) {

         List<UserResponse> allCustomers = repo
                 .findAll()
                 .stream()
                 .map(mapper::fromCustomer)
                 .toList();

         LocalDate today = LocalDate.now();
         List<CustomerReportResponse> report = new ArrayList<>();

         switch (period.toLowerCase()) {
             case "day":
                 for (int hour = 0; hour < 24; hour++) {
                     int targetHour = hour;
                     long count = allCustomers.stream()
                             .filter(c -> c.getCreatedDate() != null
                                     && c.getCreatedDate().toLocalDate().isEqual(today)
                                     && c.getCreatedDate().getHour() == targetHour)
                             .count();
                     report.add(new CustomerReportResponse(
                             today.atTime(LocalTime.of(hour, 0)).toString(),
                             (int) count
                     ));
                 }
                 break;
             case "week":
                 LocalDate weekAgo = today.minusDays(6); // last 7 days
                 for (int i = 0; i < 7; i++) {
                     LocalDate day = weekAgo.plusDays(i);
                     long count = allCustomers.stream()
                             .filter(c -> c.getCreatedDate() != null &&
                                     c.getCreatedDate().toLocalDate().isEqual(day))
                             .count();
                     report.add(new CustomerReportResponse(day.toString(), (int) count));
                 }
                 break;

             case "month":
                 int daysInMonth = today.lengthOfMonth();
                 for (int i = 1; i <= daysInMonth; i++) {
                     LocalDate day = today.withDayOfMonth(i);
                     long count = allCustomers.stream()
                             .filter(c -> c.getCreatedDate() != null &&
                                     c.getCreatedDate().toLocalDate().isEqual(day))
                             .count();
                     report.add(new CustomerReportResponse(day.toString(), (int) count));
                 }
                 break;

             case "year":
                 for (int month = 1; month <= 12; month++) {
                     int m = month;
                     long count = allCustomers.stream()
                             .filter(c -> c.getCreatedDate() != null &&
                                     c.getCreatedDate().getMonthValue() == m &&
                                     c.getCreatedDate().getYear() == today.getYear())
                             .count();
                     report.add(new CustomerReportResponse(today.getYear() + "-" + month, (int) count));
                 }
                 break;

         }
         return report;

     }


    private void mergeCustomer(Users users, UserRequest request) {

        if (request.getCustomerId() > 0) {
            users.setCustomerId(request.getCustomerId());
        }
        if (StringUtils.isNotBlank(request.getFirstName())) {
            users.setFirstName(request.getFirstName());
        }
        if (StringUtils.isNotBlank(request.getLastName())) {
            users.setLastName(request.getLastName());
        }
        if (request.getDateOfBirth() != null) {
            users.setDateOfBirthDate(request.getDateOfBirth());
        }
        if (StringUtils.isNotBlank(request.getEmail())) {
            users.setEmail(request.getEmail());
        }
        if (StringUtils.isNotBlank(request.getPhone())) {
            users.setPhone(request.getPhone());
        }
        if (request.getLocation() != null) {
            users.setLocation(request.getLocation());
        }
        if (StringUtils.isNotBlank(request.getPassword())) {
            users.setPassword(request.getPassword());
        }
    }

}
