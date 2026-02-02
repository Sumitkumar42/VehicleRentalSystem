package com.rental.vehicle.repository.impl;

import com.rental.vehicle.model.Booking;
import com.rental.vehicle.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class BookingRepositoryImpl implements BookingRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public BookingRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper for Booking
    private final RowMapper<Booking> bookingRowMapper = (rs, rowNum) -> {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setVehicleId(rs.getInt("vehicle_id"));
        
        Timestamp bookingDate = rs.getTimestamp("booking_date");
        if (bookingDate != null) {
            booking.setBookingDate(bookingDate.toLocalDateTime());
        }
        
        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            booking.setStartDate(startDate.toLocalDate());
        }
        
        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            booking.setEndDate(endDate.toLocalDate());
        }
        
        booking.setTotalAmount(rs.getBigDecimal("total_amount"));
        booking.setStatus(rs.getString("status"));
        booking.setPaymentStatus(rs.getString("payment_status"));
        booking.setNotes(rs.getString("notes"));
        
        // If the query includes user and vehicle information (from JOINs)
        try {
            booking.setUserName(rs.getString("user_name"));
        } catch (Exception e) {
            // Column not found, ignore
        }
        
        try {
            booking.setVehicleName(rs.getString("vehicle_name"));
        } catch (Exception e) {
            // Column not found, ignore
        }
        
        return booking;
    };

    @Override
    public int save(Booking booking) {
        String sql = "INSERT INTO bookings (user_id, vehicle_id, start_date, end_date, " +
                     "total_amount, status, payment_status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getVehicleId());
            ps.setDate(3, Date.valueOf(booking.getStartDate()));
            ps.setDate(4, Date.valueOf(booking.getEndDate()));
            ps.setBigDecimal(5, booking.getTotalAmount());
            ps.setString(6, booking.getStatus());
            ps.setString(7, booking.getPaymentStatus());
            ps.setString(8, booking.getNotes());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().intValue();
    }

    @Override
    public boolean update(Booking booking) {
        String sql = "UPDATE bookings SET user_id = ?, vehicle_id = ?, start_date = ?, " +
                     "end_date = ?, total_amount = ?, status = ?, payment_status = ?, " +
                     "notes = ? WHERE booking_id = ?";
        
        int rowsAffected = jdbcTemplate.update(sql,
                booking.getUserId(),
                booking.getVehicleId(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getPaymentStatus(),
                booking.getNotes(),
                booking.getBookingId()
        );
        
        return rowsAffected > 0;
    }

    @Override
    public Optional<Booking> findById(int bookingId) {
        try {
            String sql = "SELECT b.*, " +
                         "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                         "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                         "FROM bookings b " +
                         "JOIN users u ON b.user_id = u.user_id " +
                         "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                         "WHERE b.booking_id = ?";
            Booking booking = jdbcTemplate.queryForObject(sql, bookingRowMapper, bookingId);
            return Optional.ofNullable(booking);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Booking> findAll() {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper);
    }

    @Override
    public List<Booking> findByUser(int userId) {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE b.user_id = ? " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper, userId);
    }

    @Override
    public List<Booking> findByVehicle(int vehicleId) {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE b.vehicle_id = ? " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper, vehicleId);
    }

    @Override
    public List<Booking> findByStatus(String status) {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE b.status = ? " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper, status);
    }

    @Override
    public List<Booking> findByPaymentStatus(String paymentStatus) {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE b.payment_status = ? " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper, paymentStatus);
    }

    @Override
    public List<Booking> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE (b.start_date BETWEEN ? AND ?) OR (b.end_date BETWEEN ? AND ?) " +
                     "OR (b.start_date <= ? AND b.end_date >= ?) " +
                     "ORDER BY b.booking_date DESC";
        return jdbcTemplate.query(sql, bookingRowMapper, 
                startDate, endDate, startDate, endDate, startDate, endDate);
    }

    @Override
    public List<Booking> findActiveBookings() {
        LocalDate currentDate = LocalDate.now();
        String sql = "SELECT b.*, " +
                     "CONCAT(u.first_name, ' ', u.last_name) AS user_name, " +
                     "CONCAT(v.year, ' ', v.make, ' ', v.model) AS vehicle_name " +
                     "FROM bookings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
                     "WHERE b.status = 'CONFIRMED' " +
                     "AND b.start_date <= ? AND b.end_date >= ? " +
                     "ORDER BY b.start_date";
        return jdbcTemplate.query(sql, bookingRowMapper, currentDate, currentDate);
    }

    @Override
    public boolean updateStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, status, bookingId);
        return rowsAffected > 0;
    }

    @Override
    public boolean updatePaymentStatus(int bookingId, String paymentStatus) {
        String sql = "UPDATE bookings SET payment_status = ? WHERE booking_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, paymentStatus, bookingId);
        return rowsAffected > 0;
    }

    @Override
    public boolean delete(int bookingId) {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        int rowsAffected = jdbcTemplate.update(sql, bookingId);
        return rowsAffected > 0;
    }

    @Override
    public int countBookings() {
        String sql = "SELECT COUNT(*) FROM bookings";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public int countBookingsByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, status);
    }

    @Override
    public int countBookingsByUser(int userId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, userId);
    }

    @Override
    public double calculateTotalRevenue() {
        String sql = "SELECT SUM(total_amount) FROM bookings WHERE status = 'COMPLETED'";
        Double result = jdbcTemplate.queryForObject(sql, Double.class);
        return result != null ? result : 0.0;
    }

    @Override
    public double calculateRevenueForDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT SUM(total_amount) FROM bookings " +
                     "WHERE status = 'COMPLETED' " +
                     "AND booking_date BETWEEN ? AND ?";
        Double result = jdbcTemplate.queryForObject(sql, Double.class, 
                Timestamp.valueOf(startDate.atStartOfDay()), 
                Timestamp.valueOf(endDate.plusDays(1).atStartOfDay()));
        return result != null ? result : 0.0;
    }
}