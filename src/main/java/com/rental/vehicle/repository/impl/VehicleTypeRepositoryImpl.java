package com.rental.vehicle.repository.impl;

import com.rental.vehicle.model.VehicleType;
import com.rental.vehicle.repository.VehicleTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class VehicleTypeRepositoryImpl implements VehicleTypeRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public VehicleTypeRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper for VehicleType
    private final RowMapper<VehicleType> vehicleTypeRowMapper = (rs, rowNum) -> {
        VehicleType vehicleType = new VehicleType();
        vehicleType.setTypeId(rs.getInt("type_id"));
        vehicleType.setTypeName(rs.getString("type_name"));
        vehicleType.setDescription(rs.getString("description"));
        return vehicleType;
    };

    @Override
    public int save(VehicleType vehicleType) {
        String sql = "INSERT INTO vehicle_types (type_name, description) VALUES (?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, vehicleType.getTypeName());
            ps.setString(2, vehicleType.getDescription());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().intValue();
    }

    @Override
    public boolean update(VehicleType vehicleType) {
        String sql = "UPDATE vehicle_types SET type_name = ?, description = ? WHERE type_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                vehicleType.getTypeName(),
                vehicleType.getDescription(),
                vehicleType.getTypeId()
        );
        
        return rowsAffected > 0;
    }

    @Override
    public Optional<VehicleType> findById(int typeId) {
        try {
            String sql = "SELECT * FROM vehicle_types WHERE type_id = ?";
            VehicleType vehicleType = jdbcTemplate.queryForObject(sql, vehicleTypeRowMapper, typeId);
            return Optional.ofNullable(vehicleType);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<VehicleType> findByName(String typeName) {
        try {
            String sql = "SELECT * FROM vehicle_types WHERE type_name = ?";
            VehicleType vehicleType = jdbcTemplate.queryForObject(sql, vehicleTypeRowMapper, typeName);
            return Optional.ofNullable(vehicleType);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<VehicleType> findAll() {
        String sql = "SELECT * FROM vehicle_types ORDER BY type_name";
        return jdbcTemplate.query(sql, vehicleTypeRowMapper);
    }

    @Override
    public boolean delete(int typeId) {
        String sql = "DELETE FROM vehicle_types WHERE type_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, typeId);
        return rowsAffected > 0;
    }

    @Override
    public int countVehicleTypes() {
        String sql = "SELECT COUNT(*) FROM vehicle_types";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }
}