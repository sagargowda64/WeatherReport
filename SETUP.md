# Setup Instructions

## Quick Start Guide

### 1. Prerequisites

Make sure you have the following installed:
- **Java 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+**
- **OpenWeatherMap API Key** (Get it free from [openweathermap.org](https://openweathermap.org/api))

### 2. Database Setup

1. Start your MySQL server
2. Create a database (or let the application create it automatically):
   ```sql
   CREATE DATABASE weather_db;
   ```
3. Note down your MySQL username and password

### 3. Configuration

Edit `src/main/resources/application.properties`:

```properties
# Update these with your MySQL credentials
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

# Add your OpenWeatherMap API key
weather.api.key=your_openweathermap_api_key_here
```

### 4. Get OpenWeatherMap API Key

1. Go to [https://openweathermap.org/api](https://openweathermap.org/api)
2. Sign up for a free account
3. Navigate to API Keys section
4. Generate a new API key (free tier is sufficient)
5. Copy the API key and paste it in `application.properties`

### 5. Build and Run

#### Option 1: Using Maven
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

#### Option 2: Using Java directly (after building)
```bash
# Build the project
mvn clean package

# Run the JAR file
java -jar target/weather-forecast-app-1.0.0.jar
```

### 6. Access the Application

Once the application starts successfully:
- Open your browser and navigate to: `http://localhost:8080`
- You'll be redirected to the login page
- Click "Register here" to create a new account
- After registration, login with your credentials
- Start searching for weather information!

## Features to Try

1. **Search by City Name**: Enter any city name (e.g., "London", "New York", "Tokyo")
2. **Use Your Location**: Click "use your current location" to get weather for your GPS coordinates
3. **REST API**: Access the REST API endpoints for programmatic access

## Troubleshooting

### Application won't start
- Check that MySQL is running
- Verify database credentials in `application.properties`
- Ensure port 8080 is not in use (or change `server.port` in properties)

### Weather data not loading
- Verify your OpenWeatherMap API key is correct
- Check your internet connection
- Ensure the API key has proper permissions

### Database connection errors
- Verify MySQL is running: `mysql -u root -p`
- Check database name, username, and password
- Ensure MySQL user has CREATE DATABASE privileges

## Default Configuration

- **Server Port**: 8080
- **Database Name**: weather_db (created automatically if not exists)
- **Database URL**: jdbc:mysql://localhost:3306/weather_db

## Next Steps

- Customize the UI by editing templates in `src/main/resources/templates/`
- Modify styling in `src/main/resources/static/css/style.css`
- Add more features or integrate additional APIs
