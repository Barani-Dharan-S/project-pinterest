# Development Setup Guide

## Prerequisites

- Java 17 JDK
- Node.js 18+
- Docker & Docker Compose
- PostgreSQL 12+ (if running locally)
- Git

## Quick Setup

### 1. Clone Repository
```bash
git clone <repo-url>
cd "Project Pinterest"
```

### 2. Copy Environment Files
```bash
cp .env.example .env
cp pinterest-backend/.env.example pinterest-backend/.env
cp pinterest-frontend/.env.example pinterest-frontend/.env
```

### 3. Update Environment Variables
Edit `.env` and set:
- Database credentials
- OpenAI API key
- JWT secret

### 4. Start Development Stack

#### Option A: Docker Compose (Easiest)
```bash
docker-compose up --build
```

#### Option B: Local Development

**Terminal 1 - Start Database:**
```bash
docker run -d \
  --name pinterest-postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=pinterest_automation \
  -p 5432:5432 \
  postgres:16-alpine
```

**Terminal 2 - Backend:**
```bash
cd pinterest-backend
mvn spring-boot:run
```

**Terminal 3 - Frontend:**
```bash
cd pinterest-frontend
npm install
npm run dev
```

### 5. Access Applications

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api/v1
- API Docs: http://localhost:8080/api/v1/docs/ui.html
- PostgreSQL: localhost:5432

## First Run

### 1. Create Test Account
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "TestPassword123!",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "emailOrUsername": "test@example.com",
    "password": "TestPassword123!"
  }'
```

### 3. Generate Test Content
```bash
curl -X POST http://localhost:8080/api/v1/content/generate \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "niche": "home-decor",
    "topic": "minimalist-bedroom-design",
    "style": "modern",
    "targetAudience": "millennials",
    "generateImagePrompt": true,
    "generateSEOKeywords": true,
    "scoreVirality": true
  }'
```

## Useful Commands

### Backend
```bash
# Build
mvn clean package

# Run tests
mvn test

# Skip tests
mvn install -DskipTests

# Check dependencies
mvn dependency:tree

# Format code
mvn spotless:apply
```

### Frontend
```bash
# Install dependencies
npm install

# Development server
npm run dev

# Production build
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

### Docker Compose
```bash
# Start services
docker-compose up

# Start in background
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Clean up volumes
docker-compose down -v

# Rebuild images
docker-compose up --build
```

### Database
```bash
# Access PostgreSQL
psql -U postgres -h localhost -d pinterest_automation

# Common queries
SELECT * FROM users;
SELECT * FROM generated_content;
SELECT * FROM scheduled_posts;
```

## Troubleshooting

### Port Already in Use
```bash
# Find process using port 8080
lsof -i :8080

# Find process using port 3000
lsof -i :3000

# Kill process (replace PID)
kill -9 <PID>
```

### Database Connection Issues
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Check logs
docker logs pinterest-postgres

# Reset database
docker-compose down -v
docker-compose up postgres
```

### OpenAI API Errors
```bash
# Check API key
echo $OPENAI_API_KEY

# Test API connection
curl https://api.openai.com/v1/models \
  -H "Authorization: Bearer $OPENAI_API_KEY"
```

### Frontend Build Issues
```bash
# Clear node_modules
rm -rf node_modules package-lock.json
npm install

# Clear build cache
rm -rf dist
npm run build
```

## IDE Setup

### VS Code Extensions
- Extension Pack for Java
- Spring Boot Extension Pack
- ES7+ React/Redux/React-Native snippets
- Tailwind CSS IntelliSense

### IntelliJ IDEA
- Spring Boot plugin (built-in)
- Prettier extension
- Tailwind CSS plugin

## Database Migrations

To run migrations on startup:
```yaml
# application.yml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # or create-drop for dev
```

## Performance Testing

### Load Testing Backend
```bash
# Using Apache Bench
ab -n 1000 -c 10 http://localhost:8080/api/v1/auth/health

# Using wrk
wrk -t4 -c100 -d30s http://localhost:8080/api/v1/auth/health
```

### Monitoring
```bash
# View Java metrics
jps -l

# Check memory usage
jstat -gc -h 5 <PID> 1000
```

## Common Issues & Solutions

1. **JWT Token Expired**: Use refresh token endpoint
2. **CORS Error**: Check allowed origins in SecurityConfig
3. **Database Locked**: Restart PostgreSQL container
4. **API Rate Limited**: Check OpenAI usage dashboard
5. **Module Not Found**: Run `npm install` or `mvn clean install`

## Next Steps

1. Read backend README: `pinterest-backend/README.md`
2. Read frontend README: `pinterest-frontend/README.md`
3. Check API documentation: http://localhost:8080/api/v1/docs/ui.html
4. Review database schema: `pinterest-backend/src/main/resources/schema.sql`
5. Explore components: `pinterest-frontend/src/components/`

---

**Happy Coding!** 🚀
