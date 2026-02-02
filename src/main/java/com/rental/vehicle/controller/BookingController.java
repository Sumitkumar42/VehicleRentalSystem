package com.rental.vehicle.controller;

import com.rental.vehicle.model.Booking;
import com.rental.vehicle.model.User;
import com.rental.vehicle.model.Vehicle;
import com.rental.vehicle.service.BookingService;
import com.rental.vehicle.service.UserService;
import com.rental.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final VehicleService vehicleService;
    private final UserService userService;

    @Autowired
    public BookingController(BookingService bookingService, VehicleService vehicleService, UserService userService) {
        this.bookingService = bookingService;
        this.vehicleService = vehicleService;
        this.userService = userService;
    }

    // Customer booking controllers
    
    @GetMapping("/create/{vehicleId}")
    public String showBookingForm(@PathVariable("vehicleId") int vehicleId,
                                 @RequestParam(required = false) LocalDate startDate,
                                 @RequestParam(required = false) LocalDate endDate,
                                 Model model) {
        
        Optional<Vehicle> vehicle = vehicleService.getVehicleById(vehicleId);
        
        if (!vehicle.isPresent()) {
            return "redirect:/vehicles";
        }
        
        // Default to current date and next day if not provided
        LocalDate start = (startDate != null) ? startDate : LocalDate.now();
        LocalDate end = (endDate != null) ? endDate : start.plusDays(1);
        
        // Check if vehicle is available for the selected dates
        if (!bookingService.isVehicleAvailable(vehicleId, start, end)) {
            model.addAttribute("errorMessage", "Vehicle is not available for the selected dates");
            model.addAttribute("vehicle", vehicle.get());
            return "vehicles/details";
        }
        
        // Calculate booking price
        double totalPrice = bookingService.calculateBookingPrice(vehicleId, start, end);
        
        Booking booking = new Booking();
        booking.setVehicleId(vehicleId);
        booking.setStartDate(start);
        booking.setEndDate(end);
        booking.setTotalAmount(BigDecimal.valueOf(totalPrice));
        booking.setVehicleName(vehicle.get().getFullName());
        
        model.addAttribute("booking", booking);
        model.addAttribute("vehicle", vehicle.get());
        model.addAttribute("totalPrice", totalPrice);
        
        return "bookings/create";
    }

    @PostMapping("/create")
    public String createBooking(@Valid @ModelAttribute("booking") Booking booking,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        
        if (result.hasErrors()) {
            Optional<Vehicle> vehicle = vehicleService.getVehicleById(booking.getVehicleId());
            if (vehicle.isPresent()) {
                model.addAttribute("vehicle", vehicle.get());
            }
            return "bookings/create";
        }
        
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userService.getUserByUsername(auth.getName());
        
        if (!user.isPresent()) {
            return "redirect:/login";
        }
        
        // Set user ID and initial status
        booking.setUserId(user.get().getUserId());
        booking.setStatus("PENDING");
        booking.setPaymentStatus("UNPAID");
        
        // Create booking
        int bookingId = bookingService.createBooking(booking);
        
        if (bookingId > 0) {
            redirectAttributes.addFlashAttribute("successMessage", "Booking created successfully");
            return "redirect:/bookings/my-bookings";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create booking");
            return "redirect:/vehicles";
        }
    }

    @GetMapping("/my-bookings")
    public String myBookings(Model model) {
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userService.getUserByUsername(auth.getName());
        
        if (!user.isPresent()) {
            return "redirect:/login";
        }
        
        model.addAttribute("bookings", bookingService.getBookingsByUser(user.get().getUserId()));
        return "bookings/my-bookings";
    }

    @GetMapping("/details/{id}")
    public String bookingDetails(@PathVariable("id") int bookingId, Model model) {
        Optional<Booking> booking = bookingService.getBookingById(bookingId);
        
        if (!booking.isPresent()) {
            return "redirect:/bookings/my-bookings";
        }
        
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userService.getUserByUsername(auth.getName());
        
        // Check if user is authorized to view this booking
        if (user.isPresent() && 
            (user.get().getRole().equals("ADMIN") || booking.get().getUserId() == user.get().getUserId())) {
            
            model.addAttribute("booking", booking.get());
            
            Optional<Vehicle> vehicle = vehicleService.getVehicleById(booking.get().getVehicleId());
            if (vehicle.isPresent()) {
                model.addAttribute("vehicle", vehicle.get());
            }
            
            return "bookings/details";
        } else {
            return "redirect:/bookings/my-bookings";
        }
    }

    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable("id") int bookingId, RedirectAttributes redirectAttributes) {
        Optional<Booking> booking = bookingService.getBookingById(bookingId);
        
        if (!booking.isPresent()) {
            return "redirect:/bookings/my-bookings";
        }
        
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userService.getUserByUsername(auth.getName());
        
        // Check if user is authorized to cancel this booking
        if (user.isPresent() && 
            (user.get().getRole().equals("ADMIN") || booking.get().getUserId() == user.get().getUserId())) {
            
            boolean cancelled = bookingService.cancelBooking(bookingId);
            
            if (cancelled) {
                redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled successfully");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Failed to cancel booking");
            }
            
            if (user.get().getRole().equals("ADMIN")) {
                return "redirect:/bookings/admin";
            } else {
                return "redirect:/bookings/my-bookings";
            }
        } else {
            return "redirect:/bookings/my-bookings";
        }
    }

    @GetMapping("/invoice/{id}")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable("id") int bookingId) {
        Optional<Booking> booking = bookingService.getBookingById(bookingId);
        
        if (!booking.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> user = userService.getUserByUsername(auth.getName());
        
        // Check if user is authorized to download this invoice
        if (user.isPresent() && 
            (user.get().getRole().equals("ADMIN") || booking.get().getUserId() == user.get().getUserId())) {
            
            byte[] pdfBytes = bookingService.generateInvoice(bookingId);
            
            if (pdfBytes != null) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("attachment", "invoice-" + bookingId + ".pdf");
                headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
                
                return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
            }
        }
        
        return ResponseEntity.badRequest().build();
    }

    // Admin booking controllers
    
    @GetMapping("/admin")
    public String adminBookingList(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "admin/bookings/list";
    }

    @GetMapping("/admin/pending")
    public String pendingBookings(Model model) {
        model.addAttribute("bookings", bookingService.getBookingsByStatus("PENDING"));
        return "admin/bookings/pending";
    }

    @GetMapping("/admin/confirm/{id}")
    public String confirmBooking(@PathVariable("id") int bookingId, RedirectAttributes redirectAttributes) {
        boolean confirmed = bookingService.confirmBooking(bookingId);
        
        if (confirmed) {
            redirectAttributes.addFlashAttribute("successMessage", "Booking confirmed successfully");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to confirm booking");
        }
        
        return "redirect:/bookings/admin/pending";
    }

    @GetMapping("/admin/complete/{id}")
    public String completeBooking(@PathVariable("id") int bookingId, RedirectAttributes redirectAttributes) {
        boolean completed = bookingService.completeBooking(bookingId);
        
        if (completed) {
            redirectAttributes.addFlashAttribute("successMessage", "Booking marked as completed");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to complete booking");
        }
        
        return "redirect:/bookings/admin";
    }

    @GetMapping("/admin/payment/{id}")
    public String updatePaymentStatus(@PathVariable("id") int bookingId,
                                     @RequestParam("status") String paymentStatus,
                                     RedirectAttributes redirectAttributes) {
        
        boolean updated = bookingService.updatePaymentStatus(bookingId, paymentStatus);
        
        if (updated) {
            redirectAttributes.addFlashAttribute("successMessage", "Payment status updated successfully");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update payment status");
        }
        
        return "redirect:/bookings/admin";
    }

    @GetMapping("/admin/reports")
    public String bookingReports(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model) {
        
        // Default to current month if not provided
        LocalDate start = (startDate != null) ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = (endDate != null) ? endDate : LocalDate.now().plusMonths(1).withDayOfMonth(1).minusDays(1);
        
        model.addAttribute("bookings", bookingService.getBookingsByDateRange(start, end));
        model.addAttribute("totalRevenue", bookingService.calculateRevenueForDateRange(start, end));
        model.addAttribute("startDate", start);
        model.addAttribute("endDate", end);
        
        return "admin/bookings/reports";
    }
}