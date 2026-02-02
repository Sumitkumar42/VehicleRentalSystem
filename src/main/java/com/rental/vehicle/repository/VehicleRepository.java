package com.rental.vehicle.repository;

import com.rental.vehicle.model.Vehicle;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    
    // Create a new vehicle
    int save(Vehicle vehicle);
    
    // Update an existing vehicle
    boolean update(Vehicle vehicle);
    
    // Find a vehicle by ID
    Optional<Vehicle> findById(int vehicleId);
    
    // Get all vehicles
    List<Vehicle> findAll();
    
    // Get vehicles by type
    List<Vehicle> findByType(int typeId);
    
    // Get vehicles by status
    List<Vehicle> findByStatus(String status);
    
    // Get available vehicles for a date range
    List<Vehicle> findAvailableVehicles(LocalDate startDate, LocalDate endDate);
    
    // Get available vehicles by type for a date range
    List<Vehicle> findAvailableVehiclesByType(int typeId, LocalDate startDate, LocalDate endDate);
    
    // Update vehicle status
    boolean updateStatus(int vehicleId, String status);
    
    // Delete a vehicle
    boolean delete(int vehicleId);
    
    // Count total vehicles
    int countVehicles();
    
    // Count vehicles by status
    int countVehiclesByStatus(String status);
    
    // Count vehicles by type
    int countVehiclesByType(int typeId);
}