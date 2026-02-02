package com.rental.vehicle.repository;

import com.rental.vehicle.model.VehicleType;
import java.util.List;
import java.util.Optional;

public interface VehicleTypeRepository {
    
    // Create a new vehicle type
    int save(VehicleType vehicleType);
    
    // Update an existing vehicle type
    boolean update(VehicleType vehicleType);
    
    // Find a vehicle type by ID
    Optional<VehicleType> findById(int typeId);
    
    // Find a vehicle type by name
    Optional<VehicleType> findByName(String typeName);
    
    // Get all vehicle types
    List<VehicleType> findAll();
    
    // Delete a vehicle type
    boolean delete(int typeId);
    
    // Count total vehicle types
    int countVehicleTypes();
}