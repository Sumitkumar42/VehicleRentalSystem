package com.rental.vehicle.service;

import com.rental.vehicle.model.Vehicle;
import com.rental.vehicle.model.VehicleType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehicleService {
    
    // Add a new vehicle
    int addVehicle(Vehicle vehicle);
    
    // Update vehicle details
    boolean updateVehicle(Vehicle vehicle);
    
    // Get vehicle by ID
    Optional<Vehicle> getVehicleById(int vehicleId);
    
    // Get all vehicles
    List<Vehicle> getAllVehicles();
    
    // Get vehicles by type
    List<Vehicle> getVehiclesByType(int typeId);
    
    // Get vehicles by status
    List<Vehicle> getVehiclesByStatus(String status);
    
    // Get available vehicles for a date range
    List<Vehicle> getAvailableVehicles(LocalDate startDate, LocalDate endDate);
    
    // Get available vehicles by type for a date range
    List<Vehicle> getAvailableVehiclesByType(int typeId, LocalDate startDate, LocalDate endDate);
    
    // Update vehicle status
    boolean updateVehicleStatus(int vehicleId, String status);
    
    // Delete a vehicle
    boolean deleteVehicle(int vehicleId);
    
    // Get all vehicle types
    List<VehicleType> getAllVehicleTypes();
    
    // Get vehicle type by ID
    Optional<VehicleType> getVehicleTypeById(int typeId);
    
    // Add a new vehicle type
    int addVehicleType(VehicleType vehicleType);
    
    // Update vehicle type
    boolean updateVehicleType(VehicleType vehicleType);
    
    // Delete a vehicle type
    boolean deleteVehicleType(int typeId);
    
    // Get dashboard statistics
    int countTotalVehicles();
    int countVehiclesByStatus(String status);
    int countVehiclesByType(int typeId);
}