package com.rental.vehicle.controller;

import com.rental.vehicle.service.BookingService;
import com.rental.vehicle.service.UserService;
import com.rental.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final VehicleService vehicleService;
    private final UserService userService;
    private final BookingService bookingService;

    @Autowired
    public HomeController(VehicleService vehicleService, UserService userService, BookingService bookingService) {
        this.vehicleService = vehicleService;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Get available vehicles for the next 30 days
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysLater = today.plusDays(30);
        
        model.addAttribute("availableVehicles", vehicleService.getAvailableVehicles(today, thirtyDaysLater));
        model.addAttribute("vehicleTypes", vehicleService.getAllVehicleTypes());
        
        return "home";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        // Add dashboard statistics
        model.addAttribute("totalUsers", userService.countTotalUsers());
        model.addAttribute("totalCustomers", userService.countUsersByRole("CUSTOMER"));
        model.addAttribute("totalVehicles", vehicleService.countTotalVehicles());
        model.addAttribute("availableVehicles", vehicleService.countVehiclesByStatus("AVAILABLE"));
        model.addAttribute("totalBookings", bookingService.countTotalBookings());
        model.addAttribute("pendingBookings", bookingService.countBookingsByStatus("PENDING"));
        model.addAttribute("confirmedBookings", bookingService.countBookingsByStatus("CONFIRMED"));
        model.addAttribute("totalRevenue", bookingService.calculateTotalRevenue());
        
        // Get current month revenue
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate lastDayOfMonth = firstDayOfMonth.plusMonths(1).minusDays(1);
        model.addAttribute("currentMonthRevenue", 
                bookingService.calculateRevenueForDateRange(firstDayOfMonth, lastDayOfMonth));
        
        // Get active bookings
        model.addAttribute("activeBookings", bookingService.getActiveBookings());
        
        return "admin/dashboard";
    }
}