# Pinterest Automation Platform - Backend

Production-ready AI-powered Pinterest automation SaaS platform built with Spring Boot 3, Java 17, and PostgreSQL.

## 🚀 Features

### Core Features
- **User Authentication**: JWT-based authentication with refresh tokens
- **AI Content Generation**: OpenAI integration for Pinterest content generation
- **Pinterest Scheduler**: Automatic posting and retry mechanism
- **Analytics Dashboard**: Real-time analytics and performance tracking
- **Prompt Engineering**: Customizable AI prompt templates
- **Multi-Account Support**: Support for multiple Pinterest accounts

### Advanced Features
- **Smart Scheduling**: Intelligent post publishing with retry logic
- **Duplicate Detection**: Automatic detection of similar content
- **SEO Optimization**: AI-powered keyword generation
- **Virality Scoring**: ML-based virality prediction
- **Cost Tracking**: OpenAI API usage and cost monitoring
- **Rate Limiting**: Built-in rate limiting protection

## 🛠️ Tech Stack

- **Framework**: Spring Boot 3.2.0
- **Java Version**: 17
- **Build Tool**: Maven
- **Database**: PostgreSQL 16
- **Authentication**: JWT (JJWT)
- **API Documentation**: OpenAPI 3.0 / Swagger
- **ORM**: Spring Data JPA
- **HTTP Client**: RestTemplate
- **Logging**: SLF4J with Logback

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.9+
- PostgreSQL 12+
- OpenAI API Key

## 🏗️ Project Structure

```
pinterest-backend/
├── src/main/java/com/pinterest/automation/
│   ├── controller/          # REST API controllers
│   ├── service/             # Business logic services
│   ├── repository/          # Data access layer
│   ├── entity/              # JPA entities
│   ├── dto/                 # Data transfer objects
│   ├── security/            # Security configurations
│   ├── config/              # Application configurations
│   ├── scheduler/           # Job scheduling
│   ├── ai/                  # AI integration
│   ├── exception/           # Exception handling
│   └── util/                # Utility classes
├── src/main/resources/
│   ├── application.yml      # Main configuration
│   ├── application-dev.yml  # Development config
│   ├── application-prod.yml # Production config
│   └── schema.sql           # Database schema
├── pom.xml                  # Maven dependencies
└── Dockerfile               # Docker configuration
```

## 🔧 Configuration

### Environment Variables

Create a `.env` file or set these environment variables:

```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=pinterest_automation
DB_USERNAME=postgres
DB_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=your-super-secret-key-change-in-production-very-long-string
JWT_EXPIRATION=3600000          # 1 hour in ms
JWT_REFRESH_EXPIRATION=604800000 # 7 days in ms

# OpenAI Configuration
OPENAI_API_KEY=sk-...
OPENAI_MODEL=gpt-4-turbo
OPENAI_ORG_ID=org-...

# Server Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
```

### Application Configuration Files

**application.yml** - Common configuration
**application-dev.yml** - Development overrides
**application-prod.yml** - Production overrides

## 📦 Installation

### 1. Clone and Build

```bash
cd pinterest-backend
mvn clean install
```

### 2. Setup Database

```bash
# Using Docker (Recommended)
docker-compose up postgres

# Or manually create PostgreSQL database
createdb -U postgres pinterest_automation
psql -U postgres -d pinterest_automation -f src/main/resources/schema.sql
```

### 3. Configure Environment

```bash
cp .env.example .env
# Edit .env with your actual values
```

### 4. Run Application

```bash
# Development
mvn spring-boot:run

# With active profile
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

## 🚀 Running with Docker

### Option 1: Docker Compose (Complete Stack)

```bash
docker-compose up --build
```

This will start:
- PostgreSQL Database
- Redis Cache
- Backend API (port 8080)
- Frontend (port 3000)

### Option 2: Docker Individual Service

```bash
# Build backend image
docker build -t pinterest-backend:latest .

# Run container
docker run -p 8080:8080 \
  -e DB_HOST=localhost \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=postgres \
  -e OPENAI_API_KEY=sk-... \
  pinterest-backend:latest
```

## 📚 API Documentation

Once the application is running, access the API documentation:

- **Swagger UI**: http://localhost:8080/api/v1/docs/ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v1/docs/api

## 🔐 Authentication Flow

### 1. Register User

```bash
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "user123",
  "email": "user@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "access_token": "eyJhbGc...",
    "refresh_token": "eyJhbGc...",
    "token_type": "Bearer",
    "expires_in": 3600
  }
}
```

### 2. Login

```bash
POST /api/v1/auth/login
Content-Type: application/json

{
  "emailOrUsername": "user@example.com",
  "password": "SecurePassword123!"
}
```

### 3. Use Access Token

Include the access token in the Authorization header:

```bash
GET /api/v1/content
Authorization: Bearer eyJhbGc...
```

### 4. Refresh Token

```bash
POST /api/v1/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "eyJhbGc..."
}
```

## 🤖 AI Content Generation API

### Generate Content

```bash
POST /api/v1/content/generate
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "niche": "home-decor",
  "topic": "minimalist-bedroom-design",
  "style": "modern",
  "targetAudience": "millennials",
  "generateImagePrompt": true,
  "generateSEOKeywords": true,
  "scoreVirality": true
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": "uuid-...",
    "niche": "home-decor",
    "topic": "minimalist-bedroom-design",
    "title": "5 Minimalist Bedroom Ideas for Maximum Serenity",
    "description": "Transform your bedroom into a serene sanctuary...",
    "hashtags": "#minimalisme #bedroomdecor #interiordesign ...",
    "imagePrompt": "A serene minimalist bedroom with white walls...",
    "keywords": "minimalist bedroom, bedroom decor, interior design...",
    "viralityScore": 78.5,
    "status": "DRAFT"
  }
}
```

## 📅 Scheduling Posts

```bash
POST /api/v1/scheduler
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "contentId": "content-uuid",
  "scheduledAt": "2024-06-15T14:30:00",
  "pinterestAccountId": "account-uuid"
}
```

## 📊 Analytics API

```bash
GET /api/v1/analytics/latest
Authorization: Bearer <access_token>
```

## 🔄 Database Schema Overview

### Core Tables
- **users**: User accounts with authentication
- **roles**: Role definitions
- **user_roles**: User-role mapping

### Content Tables
- **generated_content**: AI-generated content
- **prompt_templates**: AI prompt configurations
- **pinterest_accounts**: Connected Pinterest accounts

### Operational Tables
- **scheduled_posts**: Scheduled posts with status tracking
- **ai_usage_logs**: AI API usage and costs
- **analytics**: Daily analytics metrics

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn clean test jacoco:report
```

## 🚨 Error Handling

The API returns structured error responses:

```json
{
  "success": false,
  "message": "Validation failed",
  "error": "Field errors",
  "statusCode": 400,
  "timestamp": 1628567890000
}
```

### Error Status Codes
- **400**: Bad Request - Validation failed
- **401**: Unauthorized - Missing or invalid authentication
- **404**: Not Found - Resource not found
- **409**: Conflict - Duplicate resource
- **500**: Internal Server Error

## 📈 Performance Considerations

- Connection pooling enabled (Hikari CP)
- Lazy loading for related entities
- Indexed database columns for common queries
- Scheduled batch jobs for analytics updates
- JWT token expiration for security

## 🔒 Security Features

- Password encryption with BCrypt (strength 12)
- JWT token-based authentication
- CORS configuration
- SQL injection protection via parameterized queries
- HTTPS ready (configure in production)
- Rate limiting headers
- Secure header configuration

## 🐛 Troubleshooting

### Database Connection Issues

```bash
# Check PostgreSQL is running
psql -U postgres -h localhost -c "SELECT 1"

# Verify connection details
cat .env | grep DB_
```

### JWT Token Expired

```bash
# Get new access token using refresh token
POST /api/v1/auth/refresh-token
```

### OpenAI API Errors

```bash
# Verify API key
echo $OPENAI_API_KEY

# Check API usage on OpenAI dashboard
```

## 📝 Logging

Logs are configured in `application.yml`:

```yaml
logging:
  level:
    root: INFO
    com.pinterest.automation: DEBUG
```

Access logs at: `logs/application.log`

## 📦 Dependencies

See `pom.xml` for all dependencies. Key packages:
- Spring Boot 3.2.0
- Spring Security 6.2.0
- Spring Data JPA 3.2.0
- JJWT 0.12.3 (JWT)
- OpenAI Java SDK 0.10.0
- Lombok 1.18.30
- PostgreSQL Driver 42.7.1
- SpringDoc OpenAPI 2.0.0

## 🚀 Deployment

### Docker Push to Registry

```bash
docker build -t your-registry/pinterest-backend:latest .
docker push your-registry/pinterest-backend:latest
```

### Kubernetes Deployment

See `k8s/deployment.yaml` for Kubernetes configurations.

### Environment-Specific Configurations

- **Development**: http://localhost:8080 (application-dev.yml)
- **Staging**: Use staging credentials (application-staging.yml)
- **Production**: Use production credentials (application-prod.yml)

## 📞 Support

For issues or questions:
1. Check API documentation at http://localhost:8080/api/v1/docs/ui.html
2. Review logs: `tail -f logs/application.log`
3. Check GitHub issues
4. Contact support@pinterestautomation.com

## 📄 License

Proprietary - All rights reserved

## 🔄 Development Workflow

1. Create a feature branch
2. Make changes
3. Run tests: `mvn test`
4. Build: `mvn clean package`
5. Commit with clear messages
6. Create pull request

## 📊 API Response Format

All API responses follow this format:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "statusCode": 200,
  "timestamp": 1628567890000
}
```

---

**Last Updated**: June 2024
**Version**: 1.0.0
