<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<%@ include file="layouts/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-8 col-lg-6">
        <div class="card shadow">
            <div class="card-body p-5">
                <h2 class="card-title text-center mb-4">Create an Account</h2>
                
                <form:form action="/register" method="post" modelAttribute="user">
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="firstName" class="form-label">First Name</label>
                            <form:input path="firstName" class="form-control" required="true" />
                            <form:errors path="firstName" cssClass="text-danger" />
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="lastName" class="form-label">Last Name</label>
                            <form:input path="lastName" class="form-control" required="true" />
                            <form:errors path="lastName" cssClass="text-danger" />
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="email" class="form-label">Email</label>
                        <form:input path="email" type="email" class="form-control" required="true" />
                        <form:errors path="email" cssClass="text-danger" />
                    </div>
                    
                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <form:input path="username" class="form-control" required="true" />
                        <form:errors path="username" cssClass="text-danger" />
                    </div>
                    
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="password" class="form-label">Password</label>
                            <form:password path="password" class="form-control" required="true" />
                            <form:errors path="password" cssClass="text-danger" />
                        </div>
                        
                        <div class="col-md-6 mb-3">
                            <label for="confirmPassword" class="form-label">Confirm Password</label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                            <div class="invalid-feedback" id="passwordMatchError" style="display: none;">
                                Passwords do not match
                            </div>
                        </div>
                    </div>
                    
                    <div class="mb-3">
                        <label for="phone" class="form-label">Phone Number</label>
                        <form:input path="phone" class="form-control" />
                        <form:errors path="phone" cssClass="text-danger" />
                    </div>
                    
                    <div class="mb-3">
                        <label for="address" class="form-label">Address</label>
                        <form:textarea path="address" class="form-control" rows="3" />
                        <form:errors path="address" cssClass="text-danger" />
                    </div>
                    
                    <div class="mb-3 form-check">
                        <input type="checkbox" class="form-check-input" id="termsAgreement" required>
                        <label class="form-check-label" for="termsAgreement">
                            I agree to the <a href="#">Terms of Service</a> and <a href="#">Privacy Policy</a>
                        </label>
                    </div>
                    
                    <div class="d-grid gap-2">
                        <button type="submit" class="btn btn-primary">Register</button>
                    </div>
                </form:form>
                
                <div class="mt-4 text-center">
                    <p>Already have an account? <a href="<c:url value='/login'/>">Login here</a></p>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const form = document.querySelector('form');
        const password = document.getElementById('password');
        const confirmPassword = document.getElementById('confirmPassword');
        const passwordMatchError = document.getElementById('passwordMatchError');
        
        // Check if passwords match
        function validatePasswordMatch() {
            if (password.value !== confirmPassword.value) {
                confirmPassword.setCustomValidity('Passwords do not match');
                passwordMatchError.style.display = 'block';
                return false;
            } else {
                confirmPassword.setCustomValidity('');
                passwordMatchError.style.display = 'none';
                return true;
            }
        }
        
        // Add event listeners
        confirmPassword.addEventListener('input', validatePasswordMatch);
        password.addEventListener('input', function() {
            if (confirmPassword.value) {
                validatePasswordMatch();
            }
        });
        
        form.addEventListener('submit', function(event) {
            if (!validatePasswordMatch()) {
                event.preventDefault();
            }
        });
    });
</script>

<%@ include file="layouts/footer.jsp" %>