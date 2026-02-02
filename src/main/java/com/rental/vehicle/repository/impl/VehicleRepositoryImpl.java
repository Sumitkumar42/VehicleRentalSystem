package com.rental.vehicle.repository.impl;

import com.rental.vehicle.model.Vehicle;
import com.rental.vehicle.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class VehicleRepositoryImpl implements VehicleRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public VehicleRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper for Vehicle
    private final RowMapper<Vehicle> vehicleRowMapper = (rs, rowNum) -> {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(rs.getInt("vehicle_id"));
        vehicle.setTypeId(rs.getInt("type_id"));
        vehicle.setMake(rs.getString("make"));
        vehicle.setModel(rs.getString("model"));
        vehicle.setYear(rs.getInt("year"));
        vehicle.setRegistrationNumber(rs.getString("registration_number"));
        vehicle.setColor(rs.getString("color"));
        vehicle.setMileage(rs.getDouble("mileage"));
        vehicle.setDailyRate(rs.getBigDecimal("daily_rate"));
        vehicle.setStatus(rs.getString("status"));
        vehicle.setImageUrl(rs.getString("image_url"));
        vehicle.setDescription(rs.getString("description"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            vehicle.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            vehicle.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // If the query includes type_name (from a JOIN)
        try {
            vehicle.setTypeName(rs.getString("type_name"));
        } catch (Exception e) {
            // Column not found, ignore
        }
        
        return vehicle;
    };

    @Override
    public int save(Vehicle vehicle) {
        String sql = "INSERT INTO vehicles (type_id, make, model, year, registration_number, color, " +
                     "mileage, daily_rate, status, image_url, description) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, vehicle.getTypeId());
            ps.setString(2, vehicle.getMake());
            ps.setString(3, vehicle.getModel());
            ps.setInt(4, vehicle.getYear());
            ps.setString(5, vehicle.getRegistrationNumber());
            ps.setString(6, vehicle.getColor());
            ps.setDouble(7, vehicle.getMileage());
            ps.setBigDecimal(8, vehicle.getDailyRate());
            ps.setString(9, vehicle.getStatus());
            ps.setString(10, vehicle.getImageUrl());
            ps.setString(11, vehicle.getDescription());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().intValue();
    }

    @Override
    public boolean update(Vehicle vehicle) {
        String sql = "UPDATE vehicles SET type_id = ?, make = ?, model = ?, year = ?, " +
                     "registration_number = ?, color = ?, mileage = ?, daily_rate = ?, " +
                     "status = ?, image_url = ?, description = ? WHERE vehicle_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                vehicle.getTypeId(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getRegistrationNumber(),
                vehicle.getColor(),
                vehicle.getMileage(),
                vehicle.getDailyRate(),
                vehicle.getStatus(),
                vehicle.getImageUrl(),
                vehicle.getDescription(),
                vehicle.getVehicleId()
        );
        
        return rowsAffected > 0;
    }

    @Override
    public Optional<Vehicle> findById(int vehicleId) {
        try {
            String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                         "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                         "WHERE v.vehicle_id = ?";
            Vehicle vehicle = jdbcTemplate.queryForObject(sql, vehicleRowMapper, vehicleId);
            return Optional.ofNullable(vehicle);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                     "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                     "ORDER BY v.vehicle_id";
        return jdbcTemplate.query(sql, vehicleRowMapper);
    }

    @Override
    public List<Vehicle> findByType(int typeId) {
        String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                     "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                     "WHERE v.type_id = ? ORDER BY v.vehicle_id";
        return jdbcTemplate.query(sql, vehicleRowMapper, typeId);
    }

    @Override
    public List<Vehicle> findByStatus(String status) {
        String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                     "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                     "WHERE v.status = ? ORDER BY v.vehicle_id";
        return jdbcTemplate.query(sql, vehicleRowMapper, status);
    }

    @Override
    public List<Vehicle> findAvailableVehicles(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                     "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                     "WHERE v.status = 'AVAILABLE' " +
                     "AND v.vehicle_id NOT IN (" +
                     "  SELECT b.vehicle_id FROM bookings b " +
                     "  WHERE b.status IN ('PENDING', 'CONFIRMED') " +
                     "  AND ((b.start_date <= ? AND b.end_date >= ?) " +
                     "       OR (b.start_date <= ? AND b.end_date >= ?) " +
                     "       OR (b.start_date >= ? AND b.end_date <= ?)) " +
                     ") ORDER BY v.daily_rate";
        
        return jdbcTemplate.query(sql, vehicleRowMapper, 
                endDate, startDate, 
                startDate, startDate, 
                startDate, endDate);
    }

    @Override
    public List<Vehicle> findAvailableVehiclesByType(int typeId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT v.*, vt.type_name FROM vehicles v " +
                     "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                     "WHERE v.status = 'AVAILABLE' AND v.type_id = ? " +
                     "AND v.vehicle_id NOT IN (" +
                     "  SELECT b.vehicle_id FROM bookings b " +
                     "  WHERE b.status IN ('PENDING', 'CONFIRMED') " +
                     "  AND ((b.start_date <= ? AND b.end_date >= ?) " +
                     "       OR (b.start_date <= ? AND b.end_date >= ?) " +
                     "       OR (b.start_date >= ? AND b.end_date <= ?)) " +
                     ") ORDER BY v.daily_rate";
        
        return jdbcTemplate.query(sql, vehicleRowMapper, 
                typeId, 
                endDate, startDate, 
                startDate, startDate, 
                startDate, endDate);
    }

    @Override
    public boolean updateStatus(int vehicleId, String status) {
        String sql = "UPDATE vehicles SET status = ? WHERE vehicle_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, status, vehicleId);
        return rowsAffected > 0;
    }

    @Override
    public boolean delete(int vehicleId) {
        String sql = "DELETE FROM vehicles WHERE vehicle_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, vehicleId);
        return rowsAffected > 0;
    }

    @Override
    public int countVehicles() {
        String sql = "SELECT COUNT(*) FROM vehicles";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public int countVehiclesByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE status = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, status);
    }

    @Override
    public int countVehiclesByType(int typeId) {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE type_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, typeId);
    }
}