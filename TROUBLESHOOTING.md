# Troubleshooting Guide

## Application Not Starting (ERR_CONNECTION_REFUSED)

If you see `ERR_CONNECTION_REFUSED` when accessing `http://localhost:8080`, it means the Spring Boot application is not running. Follow these steps:

### Step 1: Check if MySQL is Running

**On Windows:**

1. **Check MySQL Service:**
   ```powershell
   Get-Service -Name MySQL*
   ```
   
   Or check in Services:
   - Press `Win + R`
   - Type `services.msc` and press Enter
   - Look for "MySQL" service
   - Make sure it's "Running"

2. **Start MySQL Service (if not running):**
   ```powershell
   Start-Service -Name MySQL80
   ```
   
   Or through Services GUI:
   - Right-click on MySQL service
   - Click "Start"

3. **Verify MySQL Connection:**
   ```powershell
   mysql -u root -p
   ```
   Enter your password when prompted. If this works, MySQL is running correctly.

**If MySQL is not installed:**
- Download and install MySQL from [mysql.com](https://dev.mysql.com/downloads/mysql/)
- During installation, remember the root password you set
- Update `application.properties` with your MySQL credentials

### Step 2: Verify Configuration

Check `src/main/resources/application.properties`:

```properties
# Make sure these match your MySQL setup
spring.datasource.username=root
spring.datasource.password=your_mysql_password

# Make sure you have your API key
weather.api.key=your_api_key_here
```

### Step 3: Start the Application

**Option 1: Using Maven (Recommended)**
```powershell
cd "C:\Users\SAGAR NB\Desktop\Poject_sgr"
mvn spring-boot:run
```

**Option 2: Using the batch file**
Double-click `start-application.bat`

**Option 3: Build and run JAR**
```powershell
mvn clean package
java -jar target/weather-forecast-app-1.0.0.jar
```

### Step 4: Check Application Logs

When you start the application, you should see output like:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

... (more logs)

Started WeatherForecastApplication in X.XXX seconds
```

**If you see errors:**

1. **MySQL Connection Error:**
   ```
   com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
   ```
   - **Solution:** Make sure MySQL is running (see Step 1)

2. **Access Denied Error:**
   ```
   Access denied for user 'root'@'localhost'
   ```
   - **Solution:** Check your MySQL username and password in `application.properties`

3. **Port Already in Use:**
   ```
   Web server failed to start. Port 8080 was already in use.
   ```
   - **Solution:** 
     - Find and stop the process using port 8080:
       ```powershell
       netstat -ano | findstr :8080
       taskkill /PID <PID> /F
       ```
     - Or change the port in `application.properties`:
       ```properties
       server.port=8081
       ```

### Step 5: Verify Application is Running

Once started successfully, you should be able to access:
- **Login Page:** http://localhost:8080/login
- **Dashboard:** http://localhost:8080/dashboard (after login)

### Quick Checklist

- [ ] MySQL is installed and running
- [ ] MySQL username/password is correct in `application.properties`
- [ ] OpenWeatherMap API key is set in `application.properties`
- [ ] Port 8080 is not in use by another application
- [ ] Java 17+ is installed
- [ ] Maven is installed
- [ ] Application starts without errors

### Common Issues and Solutions

#### Issue: "MySQL service not found"
**Solution:** MySQL is not installed. Install MySQL or use a different database.

#### Issue: "Application starts but immediately stops"
**Solution:** Check the error logs in the console. Common causes:
- Database connection failed
- Missing API key
- Configuration error

#### Issue: "Can't connect to MySQL"
**Solution:**
1. Verify MySQL is running: `mysql -u root -p`
2. Check firewall settings
3. Verify connection string in `application.properties`
4. Try using `127.0.0.1` instead of `localhost`

#### Issue: "Port 8080 already in use"
**Solution:**
1. Stop other applications using port 8080
2. Or change port in `application.properties` to 8081 or another available port

### Still Having Issues?

1. Check the console output when starting the application - it usually shows the exact error
2. Verify all prerequisites are installed correctly
3. Make sure MySQL is running before starting the application
4. Check that your firewall isn't blocking the connections

### Getting Help

If you're still experiencing issues:
1. Copy the full error message from the console
2. Check which step in the troubleshooting guide you're stuck on
3. Verify your MySQL and Java installations are correct
