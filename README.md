SkyWay Airlines Reservation System

A comprehensive airline reservation system built with Spring Boot (backend) and Vue.js (frontend). This
 system allows users to search for flights, make bookings, and manage their profiles, while administrator
rs can manage flights, users, and bookings.

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Technologies Used](#technologies-used)
- [Setup and Installation](#setup-and-installation)
- [User Guide](#user-guide)
- [Admin Guide](#admin-guide)
- [API Documentation](#api-documentation)
- [Contributing](#contributing)

## Features

### User Features

- **User Authentication**
  - Registration with email verification
  - Login with JWT authentication
  - Password reset functionality
  - User profile management

- **Flight Search and Booking**
  - Search flights by origin, destination, and date
  - Filter flights by price, departure time, and more
  - View detailed flight information
  - Select travel class (Economy, Business, First Class)
  - Add passenger details
  - Make secure payments

- **Booking Management**
  - View all bookings in a dedicated "My Bookings" section
  - Access e-tickets and boarding passes
  - Cancel bookings (if eligible)
  - Receive booking confirmations via email

- **User Profile**
  - Update personal information
  - View account details
  - Access quick links to bookings and flight search

### Admin Features

- **Flight Management**
  - Add new flights with detailed information
  - Edit existing flight details
  - Delete flights
  - Update flight status (Scheduled, Boarding, Departed, etc.)
  - Manage seat inventory

- **User Management**
  - View all registered users
  - Edit user details
  - Disable/enable user accounts
  - Assign roles (Admin, User)

- **Booking Management**
  - View all bookings in the system
  - Filter bookings by status, date, flight, etc.
  - Cancel bookings on behalf of users
  - Generate booking reports

## Project Structure

The project follows a client-server architecture with separate frontend and backend components:

### Backend Structure

```
backend/
â"œâ"€â"€ src/
â"‚   â"œâ"€â"€ main/
â"‚   â"‚   â"œâ"€â"€ java/
â"‚   â"‚   â"‚   â""â"€â"€ com/
â"‚   â"‚   â"‚       â""â"€â"€ skyway/
â"‚   â"‚   â"‚           â""â"€â"€ airline/
â"‚   â"‚   â"‚               â"œâ"€â"€ config/           # Configuration classes
â"‚   â"‚   â"‚               â"œâ"€â"€ controller/       # REST API controllers
â"‚   â"‚   â"‚               â"œâ"€â"€ model/            # Entity classes
â"‚   â"‚   â"‚               â"œâ"€â"€ payload/          # Request/Response DTOs
â"‚   â"‚   â"‚               â"œâ"€â"€ repository/       # Data access layer
â"‚   â"‚   â"‚               â"œâ"€â"€ security/         # Security configuration
â"‚   â"‚   â"‚               â""â"€â"€ service/          # Business logic
â"‚   â"‚   â""â"€â"€ resources/
â"‚   â"‚       â""â"€â"€ application.properties        # Application configuration
â"‚   â""â"€â"€ test/                                 # Test classes
â""â"€â"€ pom.xml                                   # Maven dependencies
```

### Frontend Structure

```
frontend/
â"œâ"€â"€ public/                                   # Static assets
â"œâ"€â"€ src/
â"‚   â"œâ"€â"€ assets/                               # Images, fonts, etc.
â"‚   â"œâ"€â"€ components/                           # Vue components
â"‚   â"‚   â"œâ"€â"€ Admin_Panel.vue                   # Admin dashboard
â"‚   â"‚   â"œâ"€â"€ Booking_Confirmation.vue          # Booking confirmation page
â"‚   â"‚   â"œâ"€â"€ Booking_New.vue                   # New booking form
â"‚   â"‚   â"œâ"€â"€ Home_Page.vue                     # Landing page with flight search
â"‚   â"‚   â"œâ"€â"€ Login_Page.vue                    # User login
â"‚   â"‚   â"œâ"€â"€ Profile_Page.vue                  # User profile
â"‚   â"‚   â"œâ"€â"€ Register_Page.vue                 # User registration
â"‚   â"‚   â""â"€â"€ User_Bookings.vue                 # User's bookings list
â"‚   â"œâ"€â"€ router/                               # Vue Router configuration
â"‚   â"œâ"€â"€ services/                             # API service classes
â"‚   â"‚   â"œâ"€â"€ api.js                            # Axios configuration
â"‚   â"‚   â"œâ"€â"€ auth.service.js                   # Authentication service
â"‚   â"‚   â"œâ"€â"€ booking.service.js                # Booking API calls
â"‚   â"‚   â""â"€â"€ flight.service.js                 # Flight API calls
â"‚   â"œâ"€â"€ App.vue                               # Root component
â"‚   â""â"€â"€ main.js                               # Application entry point
â"œâ"€â"€ .gitignore
â"œâ"€â"€ babel.config.js
â"œâ"€â"€ package.json                              # NPM dependencies
â""â"€â"€ vue.config.js                             # Vue CLI configuration
```

## Technologies Used

### Backend

- **Java 11**
- **Spring Boot 2.7.x**
- **Spring Security** - For authentication and authorization
- **Spring Data JPA** - For data access
- **MySQL** - Database
- **JWT** - For stateless authentication
- **Maven** - Dependency management and build tool

### Frontend

- **Vue.js 3** - JavaScript framework
- **Vue Router** - For client-side routing
- **Axios** - For HTTP requests
- **HTML5/CSS3** - For layout and styling

## Setup and Installation

### Prerequisites

- Java 11 or higher
- Node.js 14 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Backend Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/byalalli-jagadish/Airline_Reservation.git
   cd Airline_Reservation
   ```

2. Configure the database in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/skyway_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. Build and run the backend:
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```
   The backend server will start on http://localhost:8080

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Configure the API endpoint in `frontend/src/services/api.js` if needed.

4. Run the development server:
   ```bash
   npm run serve
   ```
   The frontend application will be available at http://localhost:3000

## User Guide

### Registration and Login

1. Navigate to the registration page by clicking "Register" in the navigation bar.
2. Fill in your details including full name, email, username, and password.
3. Submit the form to create your account.
4. Log in using your username and password.

### Searching for Flights

1. On the home page, enter your origin, destination, and travel dates.
2. Select the number of passengers and preferred travel class.
3. Click "Search Flights" to view available options.
4. Use filters to narrow down results by price, departure time, etc.

### Making a Booking

1. Select your preferred flight from the search results.
2. Enter passenger details for all travelers.
3. Select seats if the option is available.
4. Review your booking details.
5. Proceed to payment and complete the transaction.
6. Receive a booking confirmation with your e-ticket.

### Managing Bookings

1. Navigate to "My Bookings" from the navigation bar.
2. View all your bookings with their status and details.
3. Click on a booking to view its details, including the e-ticket and boarding pass.
4. Cancel a booking if needed (subject to cancellation policy).

### Managing Your Profile

1. Click on "Profile" in the navigation bar.
2. View and update your personal information.
3. Change your password if needed.
4. Access quick links to your bookings and flight search.

## Admin Guide

### Accessing Admin Panel

1. Log in with an admin account.
2. Click on "Admin Panel" in the navigation bar.

### Managing Flights

1. In the Admin Panel, navigate to the "Manage Flights" tab.
2. View all flights in the system with their details.
3. Add a new flight by clicking "Add New Flight" and filling in the form.
4. Edit a flight by clicking the "Edit" button next to it.
5. Delete a flight by clicking the "Delete" button (use with caution).
6. Update flight status as needed (e.g., from "Scheduled" to "Boarding").

### Managing Users

1. Navigate to the "Manage Users" tab in the Admin Panel.
2. View all registered users with their details.
3. Edit user information if needed.
4. Disable/enable user accounts.
5. Assign roles to users (Admin, User).

### Managing Bookings

1. Navigate to the "Manage Bookings" tab in the Admin Panel.
2. View all bookings in the system.
3. Filter bookings by various criteria.
4. View detailed information for each booking.
5. Cancel bookings if necessary.

## API Documentation

The backend provides a RESTful API with the following main endpoints:

### Authentication Endpoints

- `POST /api/users/register` - Register a new user
- `POST /api/users/login` - Authenticate a user and get JWT token
- `GET /api/users/profile` - Get current user profile
- `PUT /api/users/profile` - Update user profile

### Flight Endpoints

- `GET /api/flights/search` - Search for flights
- `GET /api/flights/{id}` - Get flight details
- `GET /api/flights/{id}/availability` - Check seat availability

### Booking Endpoints

- `POST /api/bookings` - Create a new booking
- `GET /api/bookings/user` - Get current user's bookings
- `GET /api/bookings/{id}` - Get booking details
- `PUT /api/bookings/{id}/cancel` - Cancel a booking

### Admin Endpoints

- `GET /api/admin/flights` - Get all flights
- `POST /api/admin/flights` - Add a new flight
- `PUT /api/admin/flights/{id}` - Update a flight
- `DELETE /api/admin/flights/{id}` - Delete a flight
- `GET /api/admin/users` - Get all users
- `PUT /api/admin/users/{id}` - Update a user
- `GET /api/admin/bookings` - Get all bookings

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature-name`
3. Commit your changes: `git commit -m 'Add some feature'`
4. Push to the branch: `git push origin feature-name`
5. Submit a pull request

---

Â© 2025 SkyWay Airlines. All rights reserved.

## Repository

This project is available on GitHub at: https://github.com/byalalli-jagadish/Airline_Reservation
Updated by: Jagadish-Byalalli18
