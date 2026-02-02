<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ include file="../layouts/header.jsp" %>

<div class="container-fluid py-4">
    <h1 class="h3 mb-4">Admin Dashboard</h1>
    
    <!-- Stats Cards -->
    <div class="row mb-4">
        <div class="col-xl-3 col-md-6 mb-4">
            <div class="card border-left-primary shadow h-100 py-2 stat-card stat-card-primary">
                <div class="card-body">
                    <div class="row no-gutters align-items-center">
                        <div class="col mr-2">
                            <div class="text-xs font-weight-bold text-primary text-uppercase mb-1">
                                Total Vehicles</div>
                            <div class="h5 mb-0 font-weight-bold text-gray-800">${totalVehicles}</div>
                        </div>
                        <div class="col-auto">
                            <i class="fas fa-car fa-2x text-gray-300 stat-card-icon"></i>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-xl-3 col-md-6 mb-4">
            <div class="card border-left-success shadow h-100 py-2 stat-card stat-card-success">
                <div class="card-body">
                    <div class="row no-gutters align-items-center">
                        <div class="col mr-2">
                            <div class="text-xs font-weight-bold text-success text-uppercase mb-1">
                                Total Revenue</div>
                            <div class="h5 mb-0 font-weight-bold text-gray-800">$<fmt:formatNumber value="${totalRevenue}" pattern="#,##0.00"/></div>
                        </div>
                        <div class="col-auto">
                            <i class="fas fa-dollar-sign fa-2x text-gray-300 stat-card-icon"></i>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-xl-3 col-md-6 mb-4">
            <div class="card border-left-info shadow h-100 py-2 stat-card stat-card-info">
                <div class="card-body">
                    <div class="row no-gutters align-items-center">
                        <div class="col mr-2">
                            <div class="text-xs font-weight-bold text-info text-uppercase mb-1">
                                Total Bookings</div>
                            <div class="h5 mb-0 font-weight-bold text-gray-800">${totalBookings}</div>
                        </div>
                        <div class="col-auto">
                            <i class="fas fa-calendar fa-2x text-gray-300 stat-card-icon"></i>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-xl-3 col-md-6 mb-4">
            <div class="card border-left-warning shadow h-100 py-2 stat-card stat-card-warning">
                <div class="card-body">
                    <div class="row no-gutters align-items-center">
                        <div class="col mr-2">
                            <div class="text-xs font-weight-bold text-warning text-uppercase mb-1">
                                Total Users</div>
                            <div class="h5 mb-0 font-weight-bold text-gray-800">${totalUsers}</div>
                        </div>
                        <div class="col-auto">
                            <i class="fas fa-users fa-2x text-gray-300 stat-card-icon"></i>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <!-- Charts Row -->
    <div class="row mb-4">
        <div class="col-xl-8 col-lg-7">
            <div class="card shadow mb-4">
                <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
                    <h6 class="m-0 font-weight-bold text-primary">Monthly Revenue</h6>
                </div>
                <div class="card-body">
                    <div class="chart-area">
                        <canvas id="revenueChart" style="height: 300px;" 
                                data-labels="Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec" 
                                data-values="4500,5000,6000,8000,10000,9000,8500,12000,11000,10500,13000,15000"></canvas>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-xl-4 col-lg-5">
            <div class="card shadow mb-4">
                <div class="card-header py-3 d-flex flex-row align-items-center justify-content-between">
                    <h6 class="m-0 font-weight-bold text-primary">Booking Status</h6>
                </div>
                <div class="card-body">
                    <div class="chart-pie pt-4 pb-2">
                        <canvas id="bookingsChart" style="height: 300px;" 
                                data-values="${pendingBookings},${confirmedBookings},${completedBookings},${cancelledBookings}"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <!-- Active Bookings -->
    <div class="card shadow mb-4">
        <div class="card-header py-3">
            <h6 class="m-0 font-weight-bold text-primary">Active Bookings</h6>
        </div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-bordered" id="activeBookingsTable" width="100%" cellspacing="0">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Customer</th>
                            <th>Vehicle</th>
                            <th>Start Date</th>
                            <th>End Date</th>
                            <th>Total</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${activeBookings}" var="booking">
                            <tr>
                                <td>${booking.bookingId}</td>
                                <td>${booking.userName}</td>
                                <td>${booking.vehicleName}</td>
                                <td><fmt:formatDate value="${booking.startDate}" pattern="MM/dd/yyyy" /></td>
                                <td><fmt:formatDate value="${booking.endDate}" pattern="MM/dd/yyyy" /></td>
                                <td>$<fmt:formatNumber value="${booking.totalAmount}" pattern="#,##0.00"/></td>
                                <td>
                                    <span class="badge bg-success">${booking.status}</span>
                                </td>
                                <td>
                                    <a href="<c:url value='/bookings/details/${booking.bookingId}'/>" class="btn btn-sm btn-info">
                                        <i class="fas fa-eye"></i>
                                    </a>
                                    <a href="<c:url value='/bookings/admin/complete/${booking.bookingId}'/>" class="btn btn-sm btn-success">
                                        <i class="fas fa-check"></i>
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty activeBookings}">
                            <tr>
                                <td colspan="8" class="text-center">No active bookings found</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    
    <!-- Quick Links -->
    <div class="row">
        <div class="col-lg-6">
            <div class="card shadow mb-4">
                <div class="card-header py-3">
                    <h6 class="m-0 font-weight-bold text-primary">Quick Actions</h6>
                </div>
                <div class="card-body">
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <a href="<c:url value='/vehicles/admin/add'/>" class="btn btn-primary btn-block">
                                <i class="fas fa-plus me-2"></i> Add New Vehicle
                            </a>
                        </div>
                        <div class="col-md-6 mb-3">
                            <a href="<c:url value='/vehicles/admin/types'/>" class="btn btn-secondary btn-block">
                                <i class="fas fa-tags me-2"></i> Manage Vehicle Types
                            </a>
                        </div>
                        <div class="col-md-6 mb-3">
                            <a href="<c:url value='/bookings/admin/pending'/>" class="btn btn-warning btn-block">
                                <i class="fas fa-clock me-2"></i> Pending Bookings
                            </a>
                        </div>
                        <div class="col-md-6 mb-3">
                            <a href="<c:url value='/bookings/admin/reports'/>" class="btn btn-info btn-block">
                                <i class="fas fa-chart-bar me-2"></i> Generate Reports
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="col-lg-6">
            <div class="card shadow mb-4">
                <div class="card-header py-3">
                    <h6 class="m-0 font-weight-bold text-primary">System Status</h6>
                </div>
                <div class="card-body">
                    <div class="mb-3">
                        <h6>Available Vehicles</h6>
                        <div class="progress">
                            <div class="progress-bar bg-success" role="progressbar" style="width: ${(availableVehicles / totalVehicles) * 100}%">
                                ${availableVehicles} / ${totalVehicles}
                            </div>
                        </div>
                    </div>
                    <div class="mb-3">
                        <h6>Pending Bookings</h6>
                        <div class="progress">
                            <div class="progress-bar bg-warning" role="progressbar" style="width: ${(pendingBookings / totalBookings) * 100}%">
                                ${pendingBookings} / ${totalBookings}
                            </div>
                        </div>
                    </div>
                    <div class="mb-3">
                        <h6>Current Month Revenue</h6>
                        <p class="h4">$<fmt:formatNumber value="${currentMonthRevenue}" pattern="#,##0.00"/></p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Include Chart.js -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<%@ include file="../layouts/footer.jsp" %>