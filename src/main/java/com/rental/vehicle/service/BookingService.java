package com.rental.vehicle.service;

import com.rental.vehicle.model.Booking;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    
    // Create a new booking
    int createBooking(Booking booking);
    
    // Update booking details
    boolean updateBooking(Booking booking);
    
    // Get booking by ID
    Optional<Booking> getBookingById(int bookingId);
    
    // Get all bookings
    List<Booking> getAllBookings();
    
    // Get bookings by user
    List<Booking> getBookingsByUser(int userId);
    
    // Get bookings by vehicle
    List<Booking> getBookingsByVehicle(int vehicleId);
    
    // Get bookings by status
    List<Booking> getBookingsByStatus(String status);
    
    // Get bookings by payment status
    List<Booking> getBookingsByPaymentStatus(String paymentStatus);
    
    // Get bookings for a date range
    List<Booking> getBookingsByDateRange(LocalDate startDate, LocalDate endDate);
    
    // Get active bookings (current date falls within booking period)
    List<Booking> getActiveBookings();
    
    // Confirm a booking
    boolean confirmBooking(int bookingId);
    
    // Cancel a booking
    boolean cancelBooking(int bookingId);
    
    // Complete a booking
    boolean completeBooking(int bookingId);
    
    // Update payment status
    boolean updatePaymentStatus(int bookingId, String paymentStatus);
    
    // Delete a booking
    boolean deleteBooking(int bookingId);
    
    // Check if a vehicle is available for a date range
    boolean isVehicleAvailable(int vehicleId, LocalDate startDate, LocalDate endDate);
    
    // Calculate booking price
    double calculateBookingPrice(int vehicleId, LocalDate startDate, LocalDate endDate);
    
    // Generate invoice for a booking
    byte[] generateInvoice(int bookingId);
    
    // Get dashboard statistics
    int countTotalBookings();
    int countBookingsByStatus(String status);
    double calculateTotalRevenue();
    double calculateRevenueForDateRange(LocalDate startDate, LocalDate endDate);
}