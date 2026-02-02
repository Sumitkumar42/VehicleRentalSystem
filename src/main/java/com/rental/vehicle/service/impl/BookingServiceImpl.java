package com.rental.vehicle.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.rental.vehicle.model.Booking;
import com.rental.vehicle.model.User;
import com.rental.vehicle.model.Vehicle;
import com.rental.vehicle.repository.BookingRepository;
import com.rental.vehicle.service.BookingService;
import com.rental.vehicle.service.UserService;
import com.rental.vehicle.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleService vehicleService;
    private final UserService userService;

    @Autowired
    public BookingServiceImpl(BookingRepository bookingRepository, 
                             VehicleService vehicleService, 
                             UserService userService) {
        this.bookingRepository = bookingRepository;
        this.vehicleService = vehicleService;
        this.userService = userService;
    }

    @Override
    public int createBooking(Booking booking) {
        // Check if vehicle is available
        if (!isVehicleAvailable(booking.getVehicleId(), booking.getStartDate(), booking.getEndDate())) {
            return -1;
        }
        
        // Calculate total amount if not set
        if (booking.getTotalAmount() == null || booking.getTotalAmount().doubleValue() <= 0) {
            double price = calculateBookingPrice(booking.getVehicleId(), booking.getStartDate(), booking.getEndDate());
            booking.setTotalAmount(BigDecimal.valueOf(price));
        }
        
        // Create booking
        int bookingId = bookingRepository.save(booking);
        
        // Update vehicle status to BOOKED if booking is confirmed
        if (bookingId > 0 && "CONFIRMED".equals(booking.getStatus())) {
            vehicleService.updateVehicleStatus(booking.getVehicleId(), "BOOKED");
        }
        
        return bookingId;
    }

    @Override
    public boolean updateBooking(Booking booking) {
        // Get existing booking
        Optional<Booking> existingBooking = bookingRepository.findById(booking.getBookingId());
        
        if (!existingBooking.isPresent()) {
            return false;
        }
        
        // Check if dates have changed and if vehicle is available for new dates
        if (!booking.getStartDate().equals(existingBooking.get().getStartDate()) ||
            !booking.getEndDate().equals(existingBooking.get().getEndDate())) {
            
            // Check availability excluding current booking
            if (!isVehicleAvailableExcludingCurrentBooking(
                    booking.getVehicleId(), 
                    booking.getStartDate(), 
                    booking.getEndDate(),
                    booking.getBookingId())) {
                return false;
            }
            
            // Recalculate total amount
            double price = calculateBookingPrice(booking.getVehicleId(), booking.getStartDate(), booking.getEndDate());
            booking.setTotalAmount(BigDecimal.valueOf(price));
        }
        
        return bookingRepository.update(booking);
    }

    @Override
    public Optional<Booking> getBookingById(int bookingId) {
        return bookingRepository.findById(bookingId);
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsByUser(int userId) {
        return bookingRepository.findByUser(userId);
    }

    @Override
    public List<Booking> getBookingsByVehicle(int vehicleId) {
        return bookingRepository.findByVehicle(vehicleId);
    }

    @Override
    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatus(status);
    }

    @Override
    public List<Booking> getBookingsByPaymentStatus(String paymentStatus) {
        return bookingRepository.findByPaymentStatus(paymentStatus);
    }

    @Override
    public List<Booking> getBookingsByDateRange(LocalDate startDate, LocalDate endDate) {
        return bookingRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<Booking> getActiveBookings() {
        return bookingRepository.findActiveBookings();
    }

    @Override
    public boolean confirmBooking(int bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        
        if (!booking.isPresent() || !"PENDING".equals(booking.get().getStatus())) {
            return false;
        }
        
        // Check if vehicle is still available
        if (!isVehicleAvailable(booking.get().getVehicleId(), 
                               booking.get().getStartDate(), 
                               booking.get().getEndDate())) {
            return false;
        }
        
        // Update booking status
        boolean updated = bookingRepository.updateStatus(bookingId, "CONFIRMED");
        
        // Update vehicle status
        if (updated) {
            vehicleService.updateVehicleStatus(booking.get().getVehicleId(), "BOOKED");
        }
        
        return updated;
    }

    @Override
    public boolean cancelBooking(int bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        
        if (!booking.isPresent() || "COMPLETED".equals(booking.get().getStatus()) || "CANCELLED".equals(booking.get().getStatus())) {
            return false;
        }
        
        // Update booking status
        boolean updated = bookingRepository.updateStatus(bookingId, "CANCELLED");
        
        // Update vehicle status if booking was confirmed
        if (updated && "CONFIRMED".equals(booking.get().getStatus())) {
            vehicleService.updateVehicleStatus(booking.get().getVehicleId(), "AVAILABLE");
        }
        
        return updated;
    }

    @Override
    public boolean completeBooking(int bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        
        if (!booking.isPresent() || !"CONFIRMED".equals(booking.get().getStatus())) {
            return false;
        }
        
        // Update booking status
        boolean updated = bookingRepository.updateStatus(bookingId, "COMPLETED");
        
        // Update vehicle status
        if (updated) {
            vehicleService.updateVehicleStatus(booking.get().getVehicleId(), "AVAILABLE");
        }
        
        return updated;
    }

    @Override
    public boolean updatePaymentStatus(int bookingId, String paymentStatus) {
        return bookingRepository.updatePaymentStatus(bookingId, paymentStatus);
    }

    @Override
    public boolean deleteBooking(int bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        
        if (!booking.isPresent()) {
            return false;
        }
        
        // Update vehicle status if booking was confirmed
        if ("CONFIRMED".equals(booking.get().getStatus())) {
            vehicleService.updateVehicleStatus(booking.get().getVehicleId(), "AVAILABLE");
        }
        
        return bookingRepository.delete(bookingId);
    }

    @Override
    public boolean isVehicleAvailable(int vehicleId, LocalDate startDate, LocalDate endDate) {
        // Check if vehicle exists and is available
        Optional<Vehicle> vehicle = vehicleService.getVehicleById(vehicleId);
        
        if (!vehicle.isPresent() || !"AVAILABLE".equals(vehicle.get().getStatus())) {
            return false;
        }
        
        // Check if there are any overlapping bookings
        List<Booking> bookings = bookingRepository.findByVehicle(vehicleId);
        
        for (Booking booking : bookings) {
            // Skip cancelled bookings
            if ("CANCELLED".equals(booking.getStatus())) {
                continue;
            }
            
            // Check for date overlap
            if (!(endDate.isBefore(booking.getStartDate()) || startDate.isAfter(booking.getEndDate()))) {
                return false;
            }
        }
        
        return true;
    }
    
    // Helper method to check availability excluding current booking
    private boolean isVehicleAvailableExcludingCurrentBooking(int vehicleId, LocalDate startDate, LocalDate endDate, int currentBookingId) {
        // Check if vehicle exists and is available or booked by current booking
        Optional<Vehicle> vehicle = vehicleService.getVehicleById(vehicleId);
        
        if (!vehicle.isPresent() || 
            (!("AVAILABLE".equals(vehicle.get().getStatus()) || "BOOKED".equals(vehicle.get().getStatus())))) {
            return false;
        }
        
        // Check if there are any overlapping bookings
        List<Booking> bookings = bookingRepository.findByVehicle(vehicleId);
        
        for (Booking booking : bookings) {
            // Skip current booking and cancelled bookings
            if (booking.getBookingId() == currentBookingId || "CANCELLED".equals(booking.getStatus())) {
                continue;
            }
            
            // Check for date overlap
            if (!(endDate.isBefore(booking.getStartDate()) || startDate.isAfter(booking.getEndDate()))) {
                return false;
            }
        }
        
        return true;
    }

    @Override
    public double calculateBookingPrice(int vehicleId, LocalDate startDate, LocalDate endDate) {
        Optional<Vehicle> vehicle = vehicleService.getVehicleById(vehicleId);
        
        if (!vehicle.isPresent()) {
            return 0.0;
        }
        
        // Calculate number of days
        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1; // inclusive of both start and end dates
        
        // Calculate total price
        return vehicle.get().getDailyRate().doubleValue() * days;
    }

    @Override
    public byte[] generateInvoice(int bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        
        if (!bookingOpt.isPresent()) {
            return null;
        }
        
        Booking booking = bookingOpt.get();
        
        // Get vehicle and user details
        Optional<Vehicle> vehicleOpt = vehicleService.getVehicleById(booking.getVehicleId());
        Optional<User> userOpt = userService.getUserById(booking.getUserId());
        
        if (!vehicleOpt.isPresent() || !userOpt.isPresent()) {
            return null;
        }
        
        Vehicle vehicle = vehicleOpt.get();
        User user = userOpt.get();
        
        // Create PDF document
        Document document = new Document();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try {
            PdfWriter.getInstance(document, baos);
            document.open();
            
            // Add title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Paragraph title = new Paragraph("INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            
            // Add invoice details
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            
            document.add(new Paragraph("Invoice #: INV-" + booking.getBookingId(), boldFont));
            document.add(new Paragraph("Date: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont));
            document.add(new Paragraph(" "));
            
            // Add customer details
            document.add(new Paragraph("Customer Details:", boldFont));
            document.add(new Paragraph("Name: " + user.getFullName(), normalFont));
            document.add(new Paragraph("Email: " + user.getEmail(), normalFont));
            document.add(new Paragraph("Phone: " + (user.getPhone() != null ? user.getPhone() : "N/A"), normalFont));
            document.add(new Paragraph(" "));
            
            // Add booking details
            document.add(new Paragraph("Booking Details:", boldFont));
            document.add(new Paragraph("Booking ID: " + booking.getBookingId(), normalFont));
            document.add(new Paragraph("Vehicle: " + vehicle.getFullName(), normalFont));
            document.add(new Paragraph("Registration Number: " + vehicle.getRegistrationNumber(), normalFont));
            document.add(new Paragraph("Rental Period: " + 
                    booking.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " to " + 
                    booking.getEndDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont));
            document.add(new Paragraph("Duration: " + booking.getDurationDays() + " days", normalFont));
            document.add(new Paragraph(" "));
            
            // Add pricing table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            
            // Add table headers
            PdfPCell cell1 = new PdfPCell(new Phrase("Description", boldFont));
            PdfPCell cell2 = new PdfPCell(new Phrase("Daily Rate", boldFont));
            PdfPCell cell3 = new PdfPCell(new Phrase("Days", boldFont));
            PdfPCell cell4 = new PdfPCell(new Phrase("Amount", boldFont));
            
            cell1.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell3.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell4.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);
            table.addCell(cell4);
            
            // Add table data
            PdfPCell descCell = new PdfPCell(new Phrase(vehicle.getFullName(), normalFont));
            PdfPCell rateCell = new PdfPCell(new Phrase("$" + vehicle.getDailyRate(), normalFont));
            PdfPCell daysCell = new PdfPCell(new Phrase(String.valueOf(booking.getDurationDays()), normalFont));
            PdfPCell amountCell = new PdfPCell(new Phrase("$" + booking.getTotalAmount(), normalFont));
            
            descCell.setHorizontalAlignment(Element.ALIGN_LEFT);
            rateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            daysCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            table.addCell(descCell);
            table.addCell(rateCell);
            table.addCell(daysCell);
            table.addCell(amountCell);
            
            // Add total row
            PdfPCell totalLabelCell = new PdfPCell(new Phrase("Total", boldFont));
            totalLabelCell.setColspan(3);
            totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            PdfPCell totalAmountCell = new PdfPCell(new Phrase("$" + booking.getTotalAmount(), boldFont));
            totalAmountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            table.addCell(totalLabelCell);
            table.addCell(totalAmountCell);
            
            document.add(table);
            document.add(new Paragraph(" "));
            
            // Add payment status
            document.add(new Paragraph("Payment Status: " + booking.getPaymentStatus(), boldFont));
            document.add(new Paragraph(" "));
            
            // Add footer
            document.add(new Paragraph("Thank you for choosing our service!", normalFont));
            
            document.close();
            return baos.toByteArray();
            
        } catch (DocumentException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public int countTotalBookings() {
        return bookingRepository.countBookings();
    }

    @Override
    public int countBookingsByStatus(String status) {
        return bookingRepository.countBookingsByStatus(status);
    }

    @Override
    public double calculateTotalRevenue() {
        return bookingRepository.calculateTotalRevenue();
    }

    @Override
    public double calculateRevenueForDateRange(LocalDate startDate, LocalDate endDate) {
        return bookingRepository.calculateRevenueForDateRange(startDate, endDate);
    }
}