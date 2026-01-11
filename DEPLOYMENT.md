# Free Hosting Guide - Weather Forecast Application

This guide covers multiple free hosting options for your Spring Boot application.

---

## 🚀 Recommended Free Hosting Platforms

### Option 1: Railway (EASIEST - Recommended) ⭐
**Free Tier:** $5 credit/month (enough for small apps)
**Best For:** Quick deployment, MySQL support, easy setup

### Option 2: Render
**Free Tier:** Free with limitations
**Best For:** Simple deployments, automatic SSL

### Option 3: Fly.io
**Free Tier:** 3 shared-cpu VMs, 3GB persistent volumes
**Best For:** Docker deployments, global distribution

### Option 4: Oracle Cloud (Always Free)
**Free Tier:** 2 VMs, 100GB storage (ALWAYS FREE)
**Best For:** Long-term hosting, full control

---

## 🎯 Option 1: Railway (Recommended - Easiest)

### Prerequisites:
- GitHub account
- Railway account (sign up at https://railway.app)

### Steps:

#### 1. Prepare Your Application

Update `application.properties` to use environment variables:

```properties
# Application Configuration
spring.application.name=Weather Forecast Application
server.port=${PORT:8080}

# MySQL Database Configuration (Railway will provide these)
spring.datasource.url=${DATABASE_URL:jdbc:mysql://localhost:3306/weather_db}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.format_sql=false

# OpenWeatherMap API Configuration (Set in Railway environment variables)
weather.api.key=${WEATHER_API_KEY:your_api_key_here}
weather.api.url=https://api.openweathermap.org/data/2.5
weather.api.timeout=5000

# Thymeleaf Configuration
spring.thymeleaf.cache=true
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html

# Logging Configuration
logging.level.com.weather=INFO
logging.level.org.springframework.web=WARN
logging.level.org.hibernate=WARN
```

#### 2. Create Procfile (for Railway)

Create a file named `Procfile` in the root directory:

```
web: java -jar target/weather-forecast-app-1.0.0.jar
```

Or use this command in `package.json` alternative - create `railway.json`:

```json
{
  "build": {
    "builder": "NIXPACKS"
  },
  "deploy": {
    "startCommand": "java -jar target/weather-forecast-app-1.0.0.jar",
    "healthcheckPath": "/login",
    "healthcheckTimeout": 100
  }
}
```

#### 3. Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO_NAME.git
git push -u origin main
```

#### 4. Deploy on Railway

1. Go to https://railway.app
2. Click "New Project"
3. Select "Deploy from GitHub repo"
4. Choose your repository
5. Railway will automatically detect Spring Boot and build it
6. Add MySQL database:
   - Click "New" → "Database" → "MySQL"
7. Set environment variables:
   - Click on your service → "Variables"
   - Add: `WEATHER_API_KEY` = your OpenWeatherMap API key
   - Railway automatically sets: `DATABASE_URL`, `DB_USER`, `DB_PASSWORD`
8. Deploy!

Your app will be live at: `https://your-app-name.up.railway.app`

---

## 🎯 Option 2: Render

### Steps:

#### 1. Update application.properties (same as Railway above)

#### 2. Create render.yaml

Create `render.yaml` in the root:

```yaml
services:
  - type: web
    name: weather-forecast-app
    env: java
    plan: free
    buildCommand: mvn clean package
    startCommand: java -jar target/weather-forecast-app-1.0.0.jar
    envVars:
      - key: WEATHER_API_KEY
        sync: false
      - key: SPRING_PROFILES_ACTIVE
        value: production
      - key: SPRING_DATASOURCE_URL
        fromDatabase:
          name: weather-db
          property: connectionString
    databases:
      - name: weather-db
        plan: free
        databaseName: weather_db
        user: weather_user
```

**Note:** Render uses PostgreSQL by default. For MySQL, you can:
- Use PostgreSQL (change dependencies) OR
- Use external MySQL (like PlanetScale free tier)

#### 3. Deploy

1. Push to GitHub
2. Go to https://render.com
3. Click "New +" → "Blueprint"
4. Connect your GitHub repo
5. Render will use `render.yaml` automatically
6. Add `WEATHER_API_KEY` in Environment Variables
7. Deploy!

---

## 🎯 Option 3: Fly.io

### Steps:

#### 1. Install Fly CLI

```bash
# Windows (PowerShell)
iwr https://fly.io/install.ps1 -useb | iex
```

#### 2. Create Dockerfile

Create `Dockerfile` in root:

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/weather-forecast-app-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 3. Initialize Fly.io

```bash
fly launch
# Follow prompts
# Select region
# Don't deploy database (we'll add MySQL separately)
```

#### 4. Add MySQL Database

```bash
flyctl postgres create --name weather-db --region bom
# Or use external MySQL service
```

#### 5. Set Environment Variables

```bash
fly secrets set WEATHER_API_KEY=your_api_key_here
fly secrets set DATABASE_URL=your_database_url
```

#### 6. Deploy

```bash
fly deploy
```

---

## 🎯 Option 4: Oracle Cloud Always Free

### Steps:

#### 1. Create Oracle Cloud Account
- Sign up at https://cloud.oracle.com
- Create Always Free tier VM (Ubuntu 22.04)

#### 2. SSH into VM

```bash
ssh opc@your-vm-ip
```

#### 3. Install Java and MySQL

```bash
# Update system
sudo apt update && sudo apt upgrade -y

# Install Java 17
sudo apt install openjdk-17-jdk -y

# Install MySQL
sudo apt install mysql-server -y
sudo mysql_secure_installation

# Install Maven
sudo apt install maven -y
```

#### 4. Configure MySQL

```bash
sudo mysql
CREATE DATABASE weather_db;
CREATE USER 'weather_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON weather_db.* TO 'weather_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

#### 5. Clone and Build

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPO.git
cd YOUR_REPO
mvn clean package
```

#### 6. Configure Firewall

```bash
sudo ufw allow 8080/tcp
sudo ufw enable
```

#### 7. Create systemd Service

Create `/etc/systemd/system/weather-app.service`:

```ini
[Unit]
Description=Weather Forecast Application
After=network.target mysql.service

[Service]
Type=simple
User=opc
WorkingDirectory=/home/opc/YOUR_REPO
Environment="WEATHER_API_KEY=your_api_key"
Environment="SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/weather_db"
Environment="SPRING_DATASOURCE_USERNAME=weather_user"
Environment="SPRING_DATASOURCE_PASSWORD=your_password"
ExecStart=/usr/bin/java -jar /home/opc/YOUR_REPO/target/weather-forecast-app-1.0.0.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

#### 8. Start Service

```bash
sudo systemctl daemon-reload
sudo systemctl enable weather-app
sudo systemctl start weather-app
sudo systemctl status weather-app
```

---

## 🔧 Database Options for Free Hosting

### Option A: Use PostgreSQL (Free on Render)
- Change dependency from MySQL to PostgreSQL
- Update `application.properties`

### Option B: External Free MySQL Services
- **PlanetScale** (Free tier): https://planetscale.com
- **Aiven** (Free trial): https://aiven.io
- **Clever Cloud** (Free tier): https://www.clever-cloud.com

### Option C: Use SQLite (No external DB needed)
- Simplest option
- Good for small apps
- Not recommended for production

---

## 📝 Quick Comparison

| Platform | Ease | MySQL Support | Free Tier | Best For |
|----------|------|---------------|-----------|----------|
| **Railway** | ⭐⭐⭐⭐⭐ | ✅ Yes | $5/month credit | Quick deployment |
| **Render** | ⭐⭐⭐⭐ | ❌ (PostgreSQL) | Free with limits | Simple apps |
| **Fly.io** | ⭐⭐⭐ | ✅ (External) | 3 VMs free | Docker apps |
| **Oracle Cloud** | ⭐⭐ | ✅ Yes | Always Free | Long-term hosting |

---

## 🎯 My Recommendation

**For beginners:** Start with **Railway** - it's the easiest and supports MySQL out of the box.

**For free long-term:** Use **Oracle Cloud Always Free** - truly free forever, but requires more setup.

**For PostgreSQL users:** Use **Render** - free PostgreSQL included.

---

## ⚠️ Important Notes

1. **API Keys**: Never commit API keys to GitHub. Use environment variables.
2. **Database URLs**: Use environment variables for database connections.
3. **Port**: Hosting platforms usually provide `PORT` environment variable.
4. **HTTPS**: Most platforms provide free SSL certificates automatically.
5. **Free Tier Limits**: 
   - Check platform documentation for limits
   - Free tiers may have:
     - Sleep/idle timeouts
     - Limited resources
     - Limited requests

---

## 🚀 Next Steps

1. Choose a platform (Railway recommended)
2. Update `application.properties` to use environment variables
3. Push code to GitHub
4. Follow platform-specific deployment steps
5. Set environment variables in hosting platform
6. Deploy!

Good luck! 🎉
