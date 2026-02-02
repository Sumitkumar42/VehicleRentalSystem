# Vehicle Rental System

A comprehensive web application for vehicle rental and management built with Spring Boot, MySQL, and Bootstrap.

## Features

- User registration and authentication
- Vehicle browsing and searching
- Online booking system
- Admin dashboard for management
- Booking management
- Vehicle management
- User management
- Reports and analytics
- Invoice generation

## Technologies Used

- **Backend**: Java, Spring Boot, Spring MVC, Spring Security, JDBC
- **Frontend**: JSP, JSTL, HTML, CSS, JavaScript, Bootstrap 5
- **Database**: MySQL
- **Build Tool**: Maven
- **Other Libraries**: iText PDF for invoice generation

## Prerequisites

- Java JDK 11 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher

## Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/yourusername/vehicle-rental-system.git
cd vehicle-rental-system
```

### 2. Configure the database

Create a MySQL database named `vehicle_rental` or run the SQL script:

```bash
mysql -u root -p < database/schema.sql
```

### 3. Configure application properties

Update the database connection settings in `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build and run the application

```bash
mvn clean install
mvn spring-boot:run
```

The application will be available at: http://localhost:8080/vehicle-rental

## Default Admin Account

- Username: admin
- Password: admin123

## Project Structure

```
vehicle-rental-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── rental/
│   │   │           └── vehicle/
│   │   │               ├── config/
│   │   │               ├── controller/
│   │   │               ├── model/
│   │   │               ├── repository/
│   │   │               ├── service/
│   │   │               └── VehicleRentalApplication.java
│   │   ├── resources/
│   │   │   └── application.properties
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── views/
│   │       └── resources/
│   │           ├── css/
│   │           ├── js/
│   │           └── images/
│   └── test/
├── database/
│   └── schema.sql
├── pom.xml
└── README.md
```

## Usage

### Customer Features

1. **Browse Vehicles**: View all available vehicles or filter by type, date, etc.
2. **Book a Vehicle**: Select dates and make a booking
3. **Manage Bookings**: View, modify, or cancel your bookings
4. **View Invoices**: Download PDF invoices for your bookings

### Admin Features

1. **Dashboard**: View system statistics and active bookings
2. **Vehicle Management**: Add, edit, or remove vehicles and vehicle types
3. **Booking Management**: Confirm, complete, or cancel bookings
4. **User Management**: Manage customer accounts
5. **Reports**: Generate and view various reports

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgements

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Bootstrap](https://getbootstrap.com/)
- [Font Awesome](https://fontawesome.com/)
- [iText PDF](https://itextpdf.com/)