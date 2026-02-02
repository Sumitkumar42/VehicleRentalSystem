<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="../layouts/header.jsp" %>

<div class="container py-5">
    <div class="row">
        <div class="col-lg-8">
            <div class="card shadow mb-4">
                <div class="card-body p-0">
                    <img src="<c:url value='${vehicle.imageUrl}'/>" class="img-fluid w-100" alt="${vehicle.make} ${vehicle.model}" 
                         onerror="this.src='https://via.placeholder.com/800x400?text=${vehicle.make}+${vehicle.model}'">
                </div>
            </div>
            
            <div class="card shadow mb-4">
                <div class="card-body">
                    <h2 class="card-title mb-3">${vehicle.year} ${vehicle.make} ${vehicle.model}</h2>
                    <span class="badge bg-${vehicle.status == 'AVAILABLE' ? 'success' : vehicle.status == 'BOOKED' ? 'warning' : 'danger'} mb-3">
                        ${vehicle.status}
                    </span>
                    
                    <p class="card-text">${vehicle.description}</p>
                    
                    <h4 class="mt-4 mb-3">Vehicle Specifications</h4>
                    <div class="row">
                        <div class="col-md-6">
                            <ul class="list-group list-group-flush">
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-car me-2"></i> Type</span>
                                    <span class="text-muted">${vehicle.typeName}</span>
                                </li>
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-calendar-alt me-2"></i> Year</span>
                                    <span class="text-muted">${vehicle.year}</span>
                                </li>
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-palette me-2"></i> Color</span>
                                    <span class="text-muted">${vehicle.color}</span>
                                </li>
                            </ul>
                        </div>
                        <div class="col-md-6">
                            <ul class="list-group list-group-flush">
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-id-card me-2"></i> Registration</span>
                                    <span class="text-muted">${vehicle.registrationNumber}</span>
                                </li>
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-tachometer-alt me-2"></i> Mileage</span>
                                    <span class="text-muted">${vehicle.mileage} km</span>
                                </li>
                                <li class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-dollar-sign me-2"></i> Daily Rate</span>
                                    <span class="text-primary fw-bold">$${vehicle.dailyRate}</span>
                                </li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-lg-4">
            <div class="card shadow mb-4">
                <div class="card-header bg-primary text-white">
                    <h5 class="card-title mb-0">Book This Vehicle</h5>
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${vehicle.status == 'AVAILABLE'}">
                            <form action="<c:url value='/bookings/create'/>" method="post">
                                <input type="hidden" name="vehicleId" value="${vehicle.vehicleId}">
                                
                                <div class="mb-3">
                                    <label for="startDate" class="form-label">Pick-up Date</label>
                                    <input type="date" class="form-control" id="startDate" name="startDate" required>
                                </div>
                                
                                <div class="mb-3">
                                    <label for="endDate" class="form-label">Return Date</label>
                                    <input type="date" class="form-control" id="endDate" name="endDate" required>
                                </div>
                                
                                <div class="mb-3">
                                    <label class="form-label">Daily Rate</label>
                                    <div class="input-group">
                                        <span class="input-group-text">$</span>
                                        <input type="text" class="form-control" value="${vehicle.dailyRate}" readonly>
                                        <span class="input-group-text">/day</span>
                                    </div>
                                </div>
                                
                                <div class="mb-3">
                                    <label class="form-label">Total Price</label>
                                    <div class="input-group">
                                        <span class="input-group-text">$</span>
                                        <input type="text" class="form-control" id="totalPrice" name="totalAmount" readonly>
                                    </div>
                                    <div class="form-text">Price calculated based on selected dates</div>
                                </div>
                                
                                <div class="d-grid">
                                    <sec:authorize access="isAuthenticated()">
                                        <button type="submit" class="btn btn-primary">Book Now</button>
                                    </sec:authorize>
                                    <sec:authorize access="!isAuthenticated()">
                                        <a href="<c:url value='/login'/>" class="btn btn-primary">Login to Book</a>
                                    </sec:authorize>
                                </div>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="alert alert-warning">
                                <i class="fas fa-exclamation-triangle me-2"></i> This vehicle is currently not available for booking.
                            </div>
                            <p>Please check back later or browse our other available vehicles.</p>
                            <div class="d-grid">
                                <a href="<c:url value='/vehicles'/>" class="btn btn-outline-primary">Browse Other Vehicles</a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            
            <div class="card shadow">
                <div class="card-header bg-light">
                    <h5 class="card-title mb-0">Need Help?</h5>
                </div>
                <div class="card-body">
                    <p>If you have any questions about this vehicle or the booking process, please don't hesitate to contact us.</p>
                    <div class="d-grid gap-2">
                        <a href="<c:url value='/contact'/>" class="btn btn-outline-secondary">
                            <i class="fas fa-envelope me-2"></i> Contact Us
                        </a>
                        <a href="tel:+1234567890" class="btn btn-outline-secondary">
                            <i class="fas fa-phone me-2"></i> Call Us
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Set minimum dates for the date pickers
        const today = new Date().toISOString().split('T')[0];
        const startDateInput = document.getElementById('startDate');
        const endDateInput = document.getElementById('endDate');
        
        if (startDateInput && endDateInput) {
            startDateInput.min = today;
            startDateInput.value = today;
            
            const tomorrow = new Date();
            tomorrow.setDate(tomorrow.getDate() + 1);
            endDateInput.min = tomorrow.toISOString().split('T')[0];
            endDateInput.value = tomorrow.toISOString().split('T')[0];
            
            // Calculate initial price
            calculatePrice();
            
            // Recalculate when dates change
            startDateInput.addEventListener('change', function() {
                const startDate = new Date(this.value);
                const endDate = new Date(endDateInput.value);
                
                if (endDate <= startDate) {
                    startDate.setDate(startDate.getDate() + 1);
                    endDateInput.value = startDate.toISOString().split('T')[0];
                }
                
                endDateInput.min = this.value;
                calculatePrice();
            });
            
            endDateInput.addEventListener('change', function() {
                calculatePrice();
            });
        }
        
        // Function to calculate total price
        function calculatePrice() {
            if (!startDateInput || !endDateInput) return;
            
            const startDate = new Date(startDateInput.value);
            const endDate = new Date(endDateInput.value);
            const dailyRate = ${vehicle.dailyRate};
            
            // Calculate number of days
            const timeDiff = endDate.getTime() - startDate.getTime();
            const days = Math.ceil(timeDiff / (1000 * 3600 * 24)) + 1; // Include both start and end days
            
            // Calculate total price
            const totalPrice = dailyRate * days;
            
            // Update total price display
            document.getElementById('totalPrice').value = totalPrice.toFixed(2);
        }
    });
</script>

<%@ include file="../layouts/footer.jsp" %>