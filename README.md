# Weather Forecast Application

An enterprise-level Spring Boot application for fetching and displaying accurate weather information using the OpenWeatherMap API.

## Features

- 🔐 **User Authentication**: Secure login and logout functionality
- 📝 **User Registration**: New user registration with validation
- 🌤️ **Weather Information**: Get weather data by city name or GPS coordinates
- 🎨 **Modern UI**: Beautiful, responsive user interface
- 🔒 **Spring Security**: Integrated security for user management
- 💾 **MySQL Database**: Persistent data storage
- 🏗️ **Enterprise Architecture**: Well-structured, maintainable codebase

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Security**: Spring Security 6
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA / Hibernate
- **Template Engine**: Thymeleaf
- **Build Tool**: Maven
- **Java Version**: 17

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- OpenWeatherMap API Key ([Get it here](https://openweathermap.org/api))

## Setup Instructions

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE weather_db;
```

### 2. Configuration

Update `src/main/resources/application.properties`:

```properties
# Update MySQL credentials
spring.datasource.username=your_username
spring.datasource.password=your_password

# Add your OpenWeatherMap API key
weather.api.key=your_openweathermap_api_key
```

### 3. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

## API Endpoints

### Web Pages
- `GET /` - Redirects to dashboard
- `GET /login` - Login page
- `GET /register` - Registration page
- `GET /dashboard` - Weather dashboard (requires authentication)
- `POST /weather` - Get weather by city name
- `GET /weather?lat={latitude}&lon={longitude}` - Get weather by coordinates
- `GET /logout` - Logout

### REST API
- `GET /api/weather/city/{cityName}` - Get weather by city (JSON)
- `GET /api/weather/coordinates?lat={lat}&lon={lon}` - Get weather by coordinates (JSON)

## Project Structure

```
src/
├── main/
│   ├── java/com/weather/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # MVC and REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── entity/          # JPA entities
│   │   ├── exception/       # Exception handlers
│   │   ├── repository/      # JPA repositories
│   │   ├── service/         # Business logic
│   │   └── WeatherForecastApplication.java
│   └── resources/
│       ├── static/          # CSS, JS, images
│       ├── templates/       # Thymeleaf templates
│       └── application.properties
└── test/                    # Test files
```

## Default Users

After first run, you can register a new user through the registration page.

## Security

- Password encryption using BCrypt
- Role-based access control
- Session management
- CSRF protection

## License

This project is open source and available for use.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
