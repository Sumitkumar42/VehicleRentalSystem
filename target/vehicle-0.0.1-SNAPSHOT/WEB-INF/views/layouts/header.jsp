<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Vehicle Rental System</title>
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.2.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.2.1/css/all.min.css">
    <!-- Custom CSS -->
    <link rel="stylesheet" href="<c:url value='/resources/css/style.css'/>">
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container">
            <a class="navbar-brand" href="<c:url value='/'/>">
                <i class="fas fa-car-side me-2"></i>Vehicle Rental
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav me-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/'/>">Home</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/vehicles'/>">Vehicles</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/about'/>">About</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/contact'/>">Contact</a>
                    </li>
                    
                    <!-- Admin Menu -->
                    <sec:authorize access="hasRole('ADMIN')">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" id="adminDropdown" role="button" data-bs-toggle="dropdown">
                                Admin
                            </a>
                            <ul class="dropdown-menu">
                                <li><a class="dropdown-item" href="<c:url value='/admin/dashboard'/>">Dashboard</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/vehicles/admin'/>">Manage Vehicles</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/vehicles/admin/types'/>">Vehicle Types</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/bookings/admin'/>">All Bookings</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/bookings/admin/pending'/>">Pending Bookings</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/bookings/admin/reports'/>">Reports</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/admin/users'/>">Manage Users</a></li>
                            </ul>
                        </li>
                    </sec:authorize>
                </ul>
                
                <!-- User Menu -->
                <ul class="navbar-nav">
                    <sec:authorize access="isAuthenticated()">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" id="userDropdown" role="button" data-bs-toggle="dropdown">
                                <i class="fas fa-user me-1"></i><sec:authentication property="principal.username" />
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li><a class="dropdown-item" href="<c:url value='/bookings/my-bookings'/>">My Bookings</a></li>
                                <li><a class="dropdown-item" href="<c:url value='/profile'/>">Profile</a></li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <form action="<c:url value='/logout'/>" method="post">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
                                        <button type="submit" class="dropdown-item">Logout</button>
                                    </form>
                                </li>
                            </ul>
                        </li>
                    </sec:authorize>
                    
                    <sec:authorize access="!isAuthenticated()">
                        <li class="nav-item">
                            <a class="nav-link" href="<c:url value='/login'/>">Login</a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="<c:url value='/register'/>">Register</a>
                        </li>
                    </sec:authorize>
                </ul>
            </div>
        </div>
    </nav>
    
    <!-- Main Content Container -->
    <div class="container mt-4 mb-5">
        <!-- Alert Messages -->
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>
        
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>
        
        <c:if test="${not empty warningMessage}">
            <div class="alert alert-warning alert-dismissible fade show" role="alert">
                ${warningMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>