# Campus Event Management System - Backend

Complete Spring Boot backend for the Campus Event Management System with JWT authentication, role-based access control, and RESTful API.

## 📁 Project Structure

```
backend/
├── src/main/java/com/campus/eventmanagement/
│   ├── CampusEventManagementApplication.java
│   │
│   ├── controller/          # REST Controllers
│   │   ├── AuthController.java
│   │   ├── AdminController.java
│   │   ├── OrganizerController.java
│   │   ├── StudentController.java
│   │   └── EventController.java
│   │
│   ├── service/             # Business Logic Layer
│   │   ├── AuthService.java
│   │   ├── EventService.java
│   │   ├── UserService.java
│   │   └── RegistrationService.java
│   │
│   ├── repository/          # Data Access Layer
│   │   ├── UserRepository.java
│   │   ├── EventRepository.java
│   │   └── RegistrationRepository.java
│   │
│   ├── model/               # Entity Models
│   │   ├── User.java
│   │   ├── Event.java
│   │   └── EventRegistration.java
│   │
│   ├── dto/                 # Data Transfer Objects
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── EventRequest.java
│   │   ├── AuthResponse.java
│   │   └── EventResponse.java
│   │
│   ├── security/            # Security Configuration
│   │   ├── JwtUtil.java
│   │   ├── JwtFilter.java
│   │   └── SecurityConfig.java
│   │
│   └── exception/           # Exception Handling
│       ├── GlobalExceptionHandler.java
│       └── CustomException.java
│
├── src/main/resources/
│   ├── application.properties
│   └── data.sql (optional)
│
└── pom.xml
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (or H2 for testing)
- IDE (IntelliJ IDEA, Eclipse, VS Code)
- Render account (for production deployment)

### Database Setup

#### Option 1: MySQL (Production)

1. Create MySQL database:
```sql
CREATE DATABASE campus_event_management;
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campus_event_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
```

#### Option 2: H2 Database (Testing/Development)

1. Update `application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:campus_event_db
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Running the Application

1. **Clone/Navigate to the project:**
   ```bash
   cd backend
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   Or run from IDE:
   - Right-click on `CampusEventManagementApplication.java`
   - Select "Run"

4. **Access the application:**
   - Backend API: `http://localhost:8080`
   - Health Check: `http://localhost:8080/health`
   - H2 Console (if using H2): `http://localhost:8080/h2-console`

## ☁️ Render Deployment (Production)

### Prerequisites

- Render account (free tier available): https://render.com
- GitHub repository with your code (or use Render's Git integration)
- Database service (MySQL/PostgreSQL on Render, Railway, or PlanetScale)

### Step-by-Step Deployment

1. **Prepare Your Code**:
   - Ensure `pom.xml` is configured correctly
   - All environment variables are ready (see below)
   - Code is pushed to GitHub (or your Git provider)

2. **Create New Web Service on Render**:
   - Go to Render Dashboard → New → Web Service
   - Connect your GitHub repository
   - Select the repository containing your backend code

3. **Configure Build Settings**:
   - **Build Command**: `mvn clean install`
   - **Start Command**: `java -jar target/*.jar`
   - **Environment**: `Java`
   - **Java Version**: `17` (or latest stable)

4. **Set Environment Variables** (CRITICAL):

   Add these in Render Dashboard → Environment Variables:

   | Variable | Value | Description |
   |----------|-------|-------------|
   | `SPRING_PROFILES_ACTIVE` | `prod` | Production profile |
   | `JWT_SECRET` | `your-strong-random-secret-key` | **REQUIRED** - Generate a strong random string |
   | `JWT_EXPIRATION` | `86400000` | Token expiration in ms (24 hours) |
   | `DATABASE_URL` | `jdbc:mysql://host:3306/dbname` | **REQUIRED** - Your database connection URL |
   | `DATABASE_USERNAME` | `your-db-username` | **REQUIRED** - Database username |
   | `DATABASE_PASSWORD` | `your-db-password` | **REQUIRED** - Database password |
   | `DATABASE_DRIVER` | `com.mysql.cj.jdbc.Driver` | MySQL driver |
   | `CORS_ORIGINS` | `https://your-project.web.app,https://your-project.firebaseapp.com` | **REQUIRED** - Your Firebase hosting URLs |
   | `LOG_LEVEL` | `INFO` | Logging level |
   | `SHOW_SQL` | `false` | Disable SQL logging in production |
   | `ERROR_INCLUDE_STACKTRACE` | `never` | Hide stack traces in production |

   **Generate JWT_SECRET**:
   ```bash
   # Option 1: Use OpenSSL
   openssl rand -base64 32
   
   # Option 2: Use online generator
   # Visit: https://www.grc.com/passwords.htm
   ```

5. **Database Configuration**:

   **Option A: Use Render PostgreSQL** (Easier):
   - Render Dashboard → New → PostgreSQL
   - Copy the Internal Database URL
   - Update environment variables accordingly
   - Note: Requires PostgreSQL driver (update pom.xml)

   **Option B: External MySQL** (Railway/PlanetScale):
   - Create MySQL database on Railway or PlanetScale
   - Copy connection string
   - Update `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`

6. **Deploy**:
   - Click "Create Web Service"
   - Render will build and deploy automatically
   - Monitor build logs for any issues

7. **Verify Deployment**:
   - Check health endpoint: `https://your-app.onrender.com/health`
   - Should return: `{"status":"UP", ...}`

### Render Configuration File (Optional)

You can use `render.yaml` for infrastructure as code:

```bash
# Deploy using render.yaml
render deploy
```

See `render.yaml` in the project root for configuration template.

### Important Notes for Render

- **Cold Starts**: Free tier services spin down after 15 minutes of inactivity. First request may take 30-60 seconds.
- **Port**: Render automatically sets `PORT` environment variable - handled by our configuration
- **Logs**: View logs in Render Dashboard → Logs tab
- **Auto-Deploy**: Enable automatic deployments on Git push
- **Custom Domain**: Add custom domain in Render Dashboard → Settings

### Health Check Endpoint

- **Endpoint**: `GET /health`
- **Response**:
  ```json
  {
    "status": "UP",
    "timestamp": "2024-01-01T12:00:00",
    "service": "Campus Event Management System",
    "version": "1.0.0"
  }
  ```

Render uses this endpoint to verify your service is running.

### Troubleshooting Render Deployment

**Issue: Build fails**
- Check build logs in Render Dashboard
- Verify Java 17 is specified
- Ensure `pom.xml` is correct

**Issue: Application crashes on start**
- Check logs for error messages
- Verify all environment variables are set
- Test database connection

**Issue: CORS errors**
- Verify `CORS_ORIGINS` includes your Firebase URL
- Check backend logs for CORS-related errors
- Ensure URLs are correct (https://)

**Issue: Database connection fails**
- Verify database credentials
- Check database is accessible from Render
- Ensure `DATABASE_URL` format is correct

**Issue: 401/403 errors**
- Verify `JWT_SECRET` is set correctly
- Check token is being sent in Authorization header
- Verify user roles are correct

### Environment Variables Summary

**Required Variables**:
- ✅ `JWT_SECRET` - Strong random string
- ✅ `DATABASE_URL` - Database connection string
- ✅ `DATABASE_USERNAME` - Database username
- ✅ `DATABASE_PASSWORD` - Database password
- ✅ `CORS_ORIGINS` - Frontend URLs (Firebase)

**Optional Variables** (with defaults):
- `SPRING_PROFILES_ACTIVE=prod`
- `JWT_EXPIRATION=86400000`
- `LOG_LEVEL=INFO`
- `SHOW_SQL=false`
- `PORT` (auto-set by Render)

## 🔐 API Endpoints

### Authentication Endpoints

#### POST /login
Login user and get JWT token.

**Request Body:**
```json
{
  "username": "admin",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "role": "ADMIN",
  "username": "admin",
  "email": "admin@campus.edu",
  "userId": 1
}
```

#### POST /register
Register new user.

**Request Body:**
```json
{
  "username": "newuser",
  "email": "user@campus.edu",
  "password": "password123",
  "role": "STUDENT"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "role": "STUDENT",
  "username": "newuser",
  "email": "user@campus.edu",
  "userId": 1
}
```

### Admin Endpoints (Requires ADMIN role)

#### GET /admin/events
Get all events (pending & approved).

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "Spring Festival",
    "description": "Annual spring festival event",
    "date": "2024-05-15T10:00:00",
    "venue": "Main Campus Ground",
    "status": "PENDING",
    "organizerName": "john_organizer",
    "organizerId": 2,
    "registrationCount": 0,
    "createdAt": "2024-04-01T09:00:00"
  }
]
```

#### PUT /admin/approve/{eventId}
Approve an event.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": 1,
  "title": "Spring Festival",
  "status": "APPROVED",
  ...
}
```

#### PUT /admin/reject/{eventId}
Reject an event.

**Headers:**
```
Authorization: Bearer {token}
```

### Organizer Endpoints (Requires ORGANIZER or ADMIN role)

#### POST /organizer/events
Create a new event.

**Headers:**
```
Authorization: Bearer {token}
```

**Request Body:**
```json
{
  "title": "Tech Talk",
  "description": "Discussion on latest technologies",
  "date": "2024-06-20T14:00:00",
  "venue": "Lecture Hall A"
}
```

**Response:**
```json
{
  "id": 1,
  "title": "Tech Talk",
  "status": "PENDING",
  ...
}
```

#### GET /organizer/events
Get organizer's own events.

**Headers:**
```
Authorization: Bearer {token}
```

### Student Endpoints (Requires STUDENT role)

#### GET /events/approved
Get all approved events.

**Headers:**
```
Authorization: Bearer {token}
```

#### POST /student/register/{eventId}
Register for an event.

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "Successfully registered for the event",
  "status": "success"
}
```

## 🔒 Security Configuration

### JWT Configuration

- **Secret Key:** Configured in `application.properties` (`jwt.secret`)
- **Token Expiration:** 24 hours (86400000 ms) - configurable
- **Algorithm:** HS256

### Role-Based Access Control

- **ADMIN:** Full access to all endpoints
- **ORGANIZER:** Can create and view own events
- **STUDENT:** Can view approved events and register

### CORS Configuration

Allowed origins:
- `http://localhost:5500`
- `http://localhost:3000`
- `http://localhost:8000`

## 🗄️ Database Schema

### Users Table
- `id` (BIGINT, PK)
- `username` (VARCHAR(50), UNIQUE)
- `email` (VARCHAR, UNIQUE)
- `password` (VARCHAR) - BCrypt hashed
- `role` (ENUM: ADMIN, ORGANIZER, STUDENT)

### Events Table
- `id` (BIGINT, PK)
- `title` (VARCHAR(200))
- `description` (TEXT)
- `date` (DATETIME)
- `venue` (VARCHAR(200))
- `status` (ENUM: PENDING, APPROVED, REJECTED)
- `organizer_id` (BIGINT, FK -> users.id)
- `created_at` (DATETIME)
- `updated_at` (DATETIME)

### Event_Registrations Table
- `id` (BIGINT, PK)
- `student_id` (BIGINT, FK -> users.id)
- `event_id` (BIGINT, FK -> events.id)
- `registered_at` (DATETIME)
- UNIQUE(student_id, event_id) - Prevents duplicate registrations

## 🧪 Testing

### Using Postman/Insomnia

1. **Register a user:**
   ```
   POST http://localhost:8080/register
   Body: {
     "username": "testuser",
     "email": "test@test.com",
     "password": "password123",
     "role": "STUDENT"
   }
   ```

2. **Login:**
   ```
   POST http://localhost:8080/login
   Body: {
     "username": "testuser",
     "password": "password123"
   }
   ```

3. **Use token in subsequent requests:**
   ```
   Authorization: Bearer {token_from_login}
   ```

### Using cURL

```bash
# Register
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@test.com","password":"password123","role":"STUDENT"}'

# Login
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

# Get approved events (with token)
curl -X GET http://localhost:8080/events/approved \
  -H "Authorization: Bearer {token}"
```

## 🔧 Configuration

### Application Properties

Key configurations in `application.properties`:

- **Server Port:** `server.port=8080`
- **Database:** MySQL or H2 configuration
- **JWT Secret:** `jwt.secret` (change in production!)
- **JWT Expiration:** `jwt.expiration=86400000` (24 hours)
- **CORS Origins:** Configured for frontend ports

### Production Considerations

1. **Change JWT Secret:** Use a strong, random secret key
2. **Use HTTPS:** Enable SSL/TLS in production
3. **Database Security:** Use strong database passwords
4. **CORS:** Configure allowed origins properly
5. **Logging:** Configure proper logging levels
6. **Error Handling:** Disable stack traces in production

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Change port in application.properties
server.port=8081
```

### Database Connection Failed
- Check MySQL is running
- Verify database credentials
- Ensure database exists

### JWT Token Issues
- Verify JWT secret key is configured
- Check token expiration
- Ensure token is sent in Authorization header

### CORS Errors
- Verify CORS origins in `SecurityConfig.java`
- Check frontend origin matches allowed origins

## 📝 Dependencies

- **Spring Boot:** 3.2.0
- **Spring Security:** JWT-based authentication
- **Spring Data JPA:** Database operations
- **Hibernate:** ORM framework
- **JJWT:** 0.12.3 for JWT handling
- **Lombok:** Code generation
- **MySQL Connector:** MySQL database driver
- **H2 Database:** In-memory database for testing

## 📄 License

This is a college project template. Feel free to modify and use as needed.

## 👨‍💻 Development Notes

- All business logic is in service layer (not controllers)
- DTOs are used for request/response mapping
- Proper exception handling with `@ControllerAdvice`
- Role-based access control with Spring Security
- Clean architecture with separation of concerns
