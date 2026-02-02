<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="layouts/header.jsp" %>

<!-- Hero Section -->
<div class="bg-dark text-white py-5 mb-5">
    <div class="container">
        <div class="row align-items-center">
            <div class="col-md-6">
                <h1 class="display-4 fw-bold">Find Your Perfect Ride</h1>
                <p class="lead">Explore our wide range of vehicles for your next adventure. From economy cars to luxury SUVs, we have the perfect vehicle for every occasion.</p>
                <a href="<c:url value='/vehicles'/>" class="btn btn-primary btn-lg">Browse Vehicles</a>
            </div>
            <div class="col-md-6">
                <img src="<c:url value='/resources/images/hero-car.jpg'/>" alt="Car Rental" class="img-fluid rounded shadow" onerror="this.src='https://via.placeholder.com/600x400?text=Vehicle+Rental'">
            </div>
        </div>
    </div>
</div>

<!-- Search Form -->
<div class="container mb-5">
    <div class="card shadow">
        <div class="card-body">
            <h3 class="card-title mb-4">Find Available Vehicles</h3>
            <form action="<c:url value='/vehicles/available'/>" method="get">
                <div class="row g-3">
                    <div class="col-md-3">
                        <label for="startDate" class="form-label">Pick-up Date</label>
                        <input type="date" class="form-control" id="startDate" name="startDate" min="${now}" required>
                    </div>
                    <div class="col-md-3">
                        <label for="endDate" class="form-label">Return Date</label>
                        <input type="date" class="form-control" id="endDate" name="endDate" min="${now}" required>
                    </div>
                    <div class="col-md-4">
                        <label for="typeId" class="form-label">Vehicle Type</label>
                        <select class="form-select" id="typeId" name="typeId">
                            <option value="">All Types</option>
                            <c:forEach items="${vehicleTypes}" var="type">
                                <option value="${type.typeId}">${type.typeName}</option>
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
</div>

<!-- Featured Vehicles -->
<div class="container mb-5">
    <h2 class="mb-4">Featured Vehicles</h2>
    <div class="row row-cols-1 row-cols-md-3 g-4">
        <c:forEach items="${availableVehicles}" var="vehicle" begin="0" end="5">
            <div class="col">
                <div class="card h-100 shadow-sm">
                    <img src="<c:url value='${vehicle.imageUrl}'/>" class="card-img-top" alt="${vehicle.make} ${vehicle.model}" 
                         onerror="this.src='https://via.placeholder.com/300x200?text=${vehicle.make}+${vehicle.model}'">
                    <div class="card-body">
                        <h5 class="card-title">${vehicle.year} ${vehicle.make} ${vehicle.model}</h5>
                        <p class="card-text text-muted">${vehicle.typeName}</p>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="text-primary fw-bold">$${vehicle.dailyRate}/day</span>
                            <a href="<c:url value='/vehicles/${vehicle.vehicleId}'/>" class="btn btn-outline-primary">View Details</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
    <div class="text-center mt-4">
        <a href="<c:url value='/vehicles'/>" class="btn btn-outline-dark">View All Vehicles</a>
    </div>
</div>

<!-- Features Section -->
<div class="container mb-5">
    <h2 class="text-center mb-4">Why Choose Us</h2>
    <div class="row g-4">
        <div class="col-md-4">
            <div class="card h-100 border-0 shadow-sm">
                <div class="card-body text-center">
                    <i class="fas fa-car fa-3x text-primary mb-3"></i>
                    <h4 class="card-title">Wide Selection</h4>
                    <p class="card-text">Choose from a diverse fleet of vehicles to suit your needs and budget.</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card h-100 border-0 shadow-sm">
                <div class="card-body text-center">
                    <i class="fas fa-dollar-sign fa-3x text-primary mb-3"></i>
                    <h4 class="card-title">Best Rates</h4>
                    <p class="card-text">Competitive pricing with no hidden fees. Get the best value for your money.</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card h-100 border-0 shadow-sm">
                <div class="card-body text-center">
                    <i class="fas fa-headset fa-3x text-primary mb-3"></i>
                    <h4 class="card-title">24/7 Support</h4>
                    <p class="card-text">Our customer service team is available round the clock to assist you.</p>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Testimonials -->
<div class="container mb-5">
    <h2 class="text-center mb-4">What Our Customers Say</h2>
    <div class="row">
        <div class="col-md-8 mx-auto">
            <div id="testimonialCarousel" class="carousel slide" data-bs-ride="carousel">
                <div class="carousel-inner">
                    <div class="carousel-item active">
                        <div class="card">
                            <div class="card-body text-center">
                                <p class="lead mb-4">"Excellent service! The booking process was smooth, and the vehicle was in perfect condition. Will definitely use again."</p>
                                <div class="d-flex justify-content-center">
                                    <div class="text-center">
                                        <h5 class="mb-0">John Smith</h5>
                                        <div class="text-warning mb-2">
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="carousel-item">
                        <div class="card">
                            <div class="card-body text-center">
                                <p class="lead mb-4">"Great experience from start to finish. The staff was friendly and helpful. The car was clean and well-maintained."</p>
                                <div class="d-flex justify-content-center">
                                    <div class="text-center">
                                        <h5 class="mb-0">Sarah Johnson</h5>
                                        <div class="text-warning mb-2">
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star-half-alt"></i>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="carousel-item">
                        <div class="card">
                            <div class="card-body text-center">
                                <p class="lead mb-4">"Affordable rates and excellent customer service. The online booking system is user-friendly and efficient."</p>
                                <div class="d-flex justify-content-center">
                                    <div class="text-center">
                                        <h5 class="mb-0">Michael Brown</h5>
                                        <div class="text-warning mb-2">
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                            <i class="fas fa-star"></i>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <button class="carousel-control-prev" type="button" data-bs-target="#testimonialCarousel" data-bs-slide="prev">
                    <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                    <span class="visually-hidden">Previous</span>
                </button>
                <button class="carousel-control-next" type="button" data-bs-target="#testimonialCarousel" data-bs-slide="next">
                    <span class="carousel-control-next-icon" aria-hidden="true"></span>
                    <span class="visually-hidden">Next</span>
                </button>
            </div>
        </div>
    </div>
</div>

<!-- Call to Action -->
<div class="bg-primary text-white py-5 mb-5">
    <div class="container text-center">
        <h2 class="mb-3">Ready to Book Your Vehicle?</h2>
        <p class="lead mb-4">Join thousands of satisfied customers who trust our service for their transportation needs.</p>
        <a href="<c:url value='/register'/>" class="btn btn-light btn-lg me-2">Sign Up Now</a>
        <a href="<c:url value='/vehicles'/>" class="btn btn-outline-light btn-lg">Browse Vehicles</a>
    </div>
</div>

<script>
    // Set minimum dates for the date pickers
    document.addEventListener('DOMContentLoaded', function() {
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('startDate').min = today;
        document.getElementById('endDate').min = today;
        
        // Set default dates (today and tomorrow)
        document.getElementById('startDate').value = today;
        
        const tomorrow = new Date();
        tomorrow.setDate(tomorrow.getDate() + 1);
        document.getElementById('endDate').value = tomorrow.toISOString().split('T')[0];
        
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

<%@ include file="layouts/footer.jsp" %>