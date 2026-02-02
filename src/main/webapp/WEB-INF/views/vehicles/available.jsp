<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="../layouts/header.jsp" %>

<div class="container py-5">
    <h1 class="mb-4">Available Vehicles</h1>
    
    <!-- Search Form -->
    <div class="card shadow mb-4">
        <div class="card-body">
            <h5 class="card-title mb-3">Find Available Vehicles</h5>
            <form action="<c:url value='/vehicles/available'/>" method="get">
                <div class="row g-3">
                    <div class="col-md-3">
                        <label for="startDate" class="form-label">Pick-up Date</label>
                        <input type="date" class="form-control" id="startDate" name="startDate" 
                               value="${startDate}" min="${now}" required>
                    </div>
                    <div class="col-md-3">
                        <label for="endDate" class="form-label">Return Date</label>
                        <input type="date" class="form-control" id="endDate" name="endDate" 
                               value="${endDate}" min="${now}" required>
                    </div>
                    <div class="col-md-4">
                        <label for="typeId" class="form-label">Vehicle Type</label>
                        <select class="form-select" id="typeId" name="typeId">
                            <option value="">All Types</option>
                            <c:forEach items="${vehicleTypes}" var="type">
                                <option value="${type.typeId}" ${selectedType != null && selectedType.typeId == type.typeId ? 'selected' : ''}>
                                    ${type.typeName}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-md-2 d-flex align-items-end">
                        <button type="submit" class="btn btn-primary w-100">Search</button>
                    </div>
                </div>
            </form>
        </div>
    </div>
    
    <!-- Search Results Summary -->
    <div class="alert alert-info mb-4">
        <c:choose>
            <c:when test="${not empty vehicles}">
                <i class="fas fa-info-circle me-2"></i> 
                Showing ${vehicles.size()} available vehicles 
                <c:if test="${selectedType != null}">
                    of type <strong>${selectedType.typeName}</strong>
                </c:if>
                from <strong><fmt:formatDate value="${startDate}" pattern="MMM dd, yyyy" /></strong> 
                to <strong><fmt:formatDate value="${endDate}" pattern="MMM dd, yyyy" /></strong>
            </c:when>
            <c:otherwise>
                <i class="fas fa-exclamation-triangle me-2"></i> 
                No vehicles available for the selected dates
                <c:if test="${selectedType != null}">
                    and vehicle type <strong>${selectedType.typeName}</strong>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>
    
    <!-- Vehicles List -->
    <div class="row row-cols-1 row-cols-md-3 g-4">
        <c:forEach items="${vehicles}" var="vehicle">
            <div class="col">
                <div class="card h-100 shadow-sm vehicle-card">
                    <img src="<c:url value='${vehicle.imageUrl}'/>" class="card-img-top" alt="${vehicle.make} ${vehicle.model}" 
                         onerror="this.src='https://via.placeholder.com/300x200?text=${vehicle.make}+${vehicle.model}'">
                    <div class="card-body">
                        <h5 class="card-title">${vehicle.year} ${vehicle.make} ${vehicle.model}</h5>
                        <p class="card-text text-muted">${vehicle.typeName}</p>
                        <p class="card-text"><small>${vehicle.description}</small></p>
                        <ul class="list-unstyled">
                            <li><i class="fas fa-palette me-2"></i> Color: ${vehicle.color}</li>
                            <li><i class="fas fa-tachometer-alt me-2"></i> Mileage: ${vehicle.mileage} km</li>
                        </ul>
                    </div>
                    <div class="card-footer bg-transparent border-top-0">
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="text-primary fw-bold">$${vehicle.dailyRate}/day</span>
                            <a href="<c:url value='/vehicles/${vehicle.vehicleId}?startDate=${startDate}&endDate=${endDate}'/>" class="btn btn-outline-primary">View Details</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
        
        <c:if test="${empty vehicles}">
            <div class="col-12 text-center py-5">
                <div class="alert alert-warning">
                    <i class="fas fa-exclamation-triangle me-2"></i> No vehicles available for the selected criteria.
                </div>
                <p>Try different dates or vehicle types, or view all our vehicles.</p>
                <a href="<c:url value='/vehicles'/>" class="btn btn-primary mt-3">View All Vehicles</a>
            </div>
        </c:if>
    </div>
</div>

<script>
    // Set minimum dates for the date pickers
    document.addEventListener('DOMContentLoaded', function() {
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('startDate').min = today;
        document.getElementById('endDate').min = today;
        
        // Ensure end date is after start date
        document.getElementById('startDate').addEventListener('change', function() {
            const startDate = new Date(this.value);
            const endDateInput = document.getElementById('endDate');
            const endDate = new Date(endDateInput.value);
            
            if (endDate <= startDate) {
                startDate.setDate(startDate.getDate() + 1);
                endDateInput.value = startDate.toISOString().split('T')[0];
            }
            
            endDateInput.min = this.value;
        });
    });
</script>

<%@ include file="../layouts/footer.jsp" %>