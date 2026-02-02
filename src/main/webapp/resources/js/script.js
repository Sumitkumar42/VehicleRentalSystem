/**
 * Vehicle Rental System JavaScript
 */

// Document Ready Function
document.addEventListener('DOMContentLoaded', function() {
    // Initialize Bootstrap tooltips
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
    
    // Initialize Bootstrap popovers
    var popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    var popoverList = popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });
    
    // Auto-hide alerts after 5 seconds
    setTimeout(function() {
        var alerts = document.querySelectorAll('.alert');
        alerts.forEach(function(alert) {
            var bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        });
    }, 5000);
    
    // Date range validation for booking forms
    var startDateInput = document.getElementById('startDate');
    var endDateInput = document.getElementById('endDate');
    
    if (startDateInput && endDateInput) {
        // Set minimum date to today
        var today = new Date().toISOString().split('T')[0];
        startDateInput.min = today;
        
        // Update end date min value when start date changes
        startDateInput.addEventListener('change', function() {
            endDateInput.min = startDateInput.value;
            
            // If end date is before start date, update it
            if (endDateInput.value && new Date(endDateInput.value) < new Date(startDateInput.value)) {
                endDateInput.value = startDateInput.value;
            }
            
            // Calculate price if price calculation elements exist
            calculatePrice();
        });
        
        // Calculate price when end date changes
        endDateInput.addEventListener('change', function() {
            calculatePrice();
        });
    }
    
    // Price calculation function
    function calculatePrice() {
        var dailyRateElement = document.getElementById('dailyRate');
        var totalPriceElement = document.getElementById('totalPrice');
        var totalAmountInput = document.getElementById('totalAmount');
        
        if (startDateInput && endDateInput && dailyRateElement && totalPriceElement) {
            var startDate = new Date(startDateInput.value);
            var endDate = new Date(endDateInput.value);
            
            // Calculate number of days
            var timeDiff = endDate.getTime() - startDate.getTime();
            var days = Math.ceil(timeDiff / (1000 * 3600 * 24)) + 1; // Include both start and end days
            
            // Get daily rate
            var dailyRate = parseFloat(dailyRateElement.dataset.rate);
            
            // Calculate total price
            var totalPrice = dailyRate * days;
            
            // Update total price display
            totalPriceElement.textContent = totalPrice.toFixed(2);
            
            // Update hidden input if it exists
            if (totalAmountInput) {
                totalAmountInput.value = totalPrice.toFixed(2);
            }
        }
    }
    
    // Confirm delete actions
    var deleteButtons = document.querySelectorAll('.btn-delete');
    deleteButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            if (!confirm('Are you sure you want to delete this item? This action cannot be undone.')) {
                e.preventDefault();
            }
        });
    });
    
    // Confirm cancel booking actions
    var cancelButtons = document.querySelectorAll('.btn-cancel-booking');
    cancelButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            if (!confirm('Are you sure you want to cancel this booking?')) {
                e.preventDefault();
            }
        });
    });
    
    // Password strength meter
    var passwordInput = document.getElementById('password');
    var passwordStrength = document.getElementById('passwordStrength');
    
    if (passwordInput && passwordStrength) {
        passwordInput.addEventListener('input', function() {
            var password = passwordInput.value;
            var strength = 0;
            
            if (password.length >= 8) strength += 1;
            if (password.match(/[a-z]+/)) strength += 1;
            if (password.match(/[A-Z]+/)) strength += 1;
            if (password.match(/[0-9]+/)) strength += 1;
            if (password.match(/[^a-zA-Z0-9]+/)) strength += 1;
            
            switch (strength) {
                case 0:
                case 1:
                    passwordStrength.className = 'progress-bar bg-danger';
                    passwordStrength.style.width = '20%';
                    passwordStrength.textContent = 'Very Weak';
                    break;
                case 2:
                    passwordStrength.className = 'progress-bar bg-warning';
                    passwordStrength.style.width = '40%';
                    passwordStrength.textContent = 'Weak';
                    break;
                case 3:
                    passwordStrength.className = 'progress-bar bg-info';
                    passwordStrength.style.width = '60%';
                    passwordStrength.textContent = 'Medium';
                    break;
                case 4:
                    passwordStrength.className = 'progress-bar bg-primary';
                    passwordStrength.style.width = '80%';
                    passwordStrength.textContent = 'Strong';
                    break;
                case 5:
                    passwordStrength.className = 'progress-bar bg-success';
                    passwordStrength.style.width = '100%';
                    passwordStrength.textContent = 'Very Strong';
                    break;
            }
        });
    }
    
    // Image preview for vehicle forms
    var vehicleImageInput = document.getElementById('vehicleImage');
    var imagePreview = document.getElementById('imagePreview');
    
    if (vehicleImageInput && imagePreview) {
        vehicleImageInput.addEventListener('change', function() {
            if (vehicleImageInput.files && vehicleImageInput.files[0]) {
                var reader = new FileReader();
                
                reader.onload = function(e) {
                    imagePreview.src = e.target.result;
                    imagePreview.style.display = 'block';
                }
                
                reader.readAsDataURL(vehicleImageInput.files[0]);
            }
        });
    }
    
    // Dashboard charts initialization (if Chart.js is included)
    if (typeof Chart !== 'undefined') {
        // Revenue Chart
        var revenueCtx = document.getElementById('revenueChart');
        if (revenueCtx) {
            var revenueChart = new Chart(revenueCtx, {
                type: 'line',
                data: {
                    labels: revenueCtx.dataset.labels.split(','),
                    datasets: [{
                        label: 'Revenue',
                        data: revenueCtx.dataset.values.split(','),
                        backgroundColor: 'rgba(78, 115, 223, 0.05)',
                        borderColor: 'rgba(78, 115, 223, 1)',
                        pointBackgroundColor: 'rgba(78, 115, 223, 1)',
                        pointBorderColor: '#fff',
                        pointHoverBackgroundColor: '#fff',
                        pointHoverBorderColor: 'rgba(78, 115, 223, 1)',
                        borderWidth: 2,
                        fill: true
                    }]
                },
                options: {
                    maintainAspectRatio: false,
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: function(value) {
                                    return '$' + value;
                                }
                            }
                        }
                    },
                    plugins: {
                        legend: {
                            display: false
                        }
                    }
                }
            });
        }
        
        // Bookings Chart
        var bookingsCtx = document.getElementById('bookingsChart');
        if (bookingsCtx) {
            var bookingsChart = new Chart(bookingsCtx, {
                type: 'doughnut',
                data: {
                    labels: ['Pending', 'Confirmed', 'Completed', 'Cancelled'],
                    datasets: [{
                        data: bookingsCtx.dataset.values.split(','),
                        backgroundColor: ['#f6c23e', '#1cc88a', '#4e73df', '#e74a3b'],
                        hoverBackgroundColor: ['#e0b138', '#17a673', '#2e59d9', '#d52a1a'],
                        hoverBorderColor: 'rgba(234, 236, 244, 1)',
                    }]
                },
                options: {
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: 'bottom'
                        }
                    },
                    cutout: '70%'
                }
            });
        }
    }
});