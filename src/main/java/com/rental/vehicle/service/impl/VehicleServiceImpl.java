package com.rental.vehicle.service.impl;

import com.rental.vehicle.model.Vehicle;
import com.rental.vehicle.model.VehicleType;
import com.rental.vehicle.repository.VehicleRepository;
import com.rental.vehicle.repository.VehicleTypeRepository;
import com.rental.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleTypeRepository vehicleTypeRepository;

    @Autowired
    public VehicleServiceImpl(VehicleRepository vehicleRepository, VehicleTypeRepository vehicleTypeRepository) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
    }

    @Override
    public int addVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    @Override
    public boolean updateVehicle(Vehicle vehicle) {
        return vehicleRepository.update(vehicle);
    }

    @Override
    public Optional<Vehicle> getVehicleById(int vehicleId) {
        return vehicleRepository.findById(vehicleId);
    }

    @Override
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    @Override
    public List<Vehicle> getVehiclesByType(int typeId) {
        return vehicleRepository.findByType(typeId);
    }

    @Override
    public List<Vehicle> getVehiclesByStatus(String status) {
        return vehicleRepository.findByStatus(status);
    }

    @Override
    public List<Vehicle> getAvailableVehicles(LocalDate startDate, LocalDate endDate) {
        return vehicleRepository.findAvailableVehicles(startDate, endDate);
    }

    @Override
    public List<Vehicle> getAvailableVehiclesByType(int typeId, LocalDate startDate, LocalDate endDate) {
        return vehicleRepository.findAvailableVehiclesByType(typeId, startDate, endDate);
    }

    @Override
    public boolean updateVehicleStatus(int vehicleId, String status) {
        return vehicleRepository.updateStatus(vehicleId, status);
    }

    @Override
    public boolean deleteVehicle(int vehicleId) {
        return vehicleRepository.delete(vehicleId);
    }

    @Override
    public List<VehicleType> getAllVehicleTypes() {
        return vehicleTypeRepository.findAll();
    }

    @Override
    public Optional<VehicleType> getVehicleTypeById(int typeId) {
        return vehicleTypeRepository.findById(typeId);
    }

    @Override
    public int addVehicleType(VehicleType vehicleType) {
        return vehicleTypeRepository.save(vehicleType);
    }

    @Override
    public boolean updateVehicleType(VehicleType vehicleType) {
        return vehicleTypeRepository.update(vehicleType);
    }

    @Override
    public boolean deleteVehicleType(int typeId) {
        return vehicleTypeRepository.delete(typeId);
    }

    @Override
    public int countTotalVehicles() {
        return vehicleRepository.countVehicles();
    }

    @Override
    public int countVehiclesByStatus(String status) {
        return vehicleRepository.countVehiclesByStatus(status);
    }

    @Override
    public int countVehiclesByType(int typeId) {
        return vehicleRepository.countVehiclesByType(typeId);
    }
}