package com.rental.vehicle.repository;

import com.rental.vehicle.model.Booking;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    
    // Create a new booking
    int save(Booking booking);
    
    // Update an existing booking
    boolean update(Booking booking);
    
    // Find a booking by ID
    Optional<Booking> findById(int bookingId);
    
    // Get all bookings
    List<Booking> findAll();
    
    // Get bookings by user
    List<Booking> findByUser(int userId);
    
    // Get bookings by vehicle
    List<Booking> findByVehicle(int vehicleId);
    
    // Get bookings by status
    List<Booking> findByStatus(String status);
    
    // Get bookings by payment status
    List<Booking> findByPaymentStatus(String paymentStatus);
    
    // Get bookings for a date range
    List<Booking> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    // Get active bookings (current date falls within booking period)
    List<Booking> findActiveBookings();
    
    // Update booking status
    boolean updateStatus(int bookingId, String status);
    
    // Update payment status
    boolean updatePaymentStatus(int bookingId, String paymentStatus);
    
    // Delete a booking
    boolean delete(int bookingId);
    
    // Count total bookings
    int countBookings();
    
    // Count bookings by status
    int countBookingsByStatus(String status);
    
    // Count bookings by user
    int countBookingsByUser(int userId);
    
    // Calculate total revenue
    double calculateTotalRevenue();
    
    // Calculate revenue for a date range
    double calculateRevenueForDateRange(LocalDate startDate, LocalDate endDate);
}