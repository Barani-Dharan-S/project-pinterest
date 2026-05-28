# Pinterest Automation Platform 🎨

**Production-Ready AI-Powered Pinterest Automation SaaS Platform**

A complete full-stack application for automating Pinterest content generation, scheduling, and analytics using OpenAI GPT-4 integration.

## 📺 Overview

This platform enables content creators and businesses to:
- **Generate AI Content**: Automatic Pinterest pin generation with titles, descriptions, hashtags
- **Smart Scheduling**: Schedule posts at optimal times with auto-retry on failures
- **Real-time Analytics**: Track engagement, impressions, and performance metrics
- **Multiple Accounts**: Manage multiple Pinterest accounts from one dashboard
- **Cost Tracking**: Monitor OpenAI API usage and costs

## 🏆 Architecture

### Tech Stack

**Backend:**
- Spring Boot 3.2 with Java 17
- PostgreSQL 16 database
- JWT authentication
- OpenAI API integration
- Spring Scheduling for automated tasks

**Frontend:**
- React 18 with Vite
- Tailwind CSS for styling
- Zustand for state management
- Recharts for analytics visualization
- Axios for API communication

**DevOps:**
- Docker & Docker Compose
- PostgreSQL container
- Redis for caching
- Multi-stage Docker builds

## 📁 Project Structure

```
Project Pinterest/
├── pinterest-backend/              # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/pinterest/automation/
│   │   │   │   ├── controller/     # REST API controllers
│   │   │   │   ├── service/        # Business logic
│   │   │   │   ├── repository/     # Data access layer
│   │   │   │   ├── entity/         # JPA entities
│   │   │   │   ├── dto/            # Data transfer objects
│   │   │   │   ├── security/       # JWT & security
│   │   │   │   ├── config/         # Spring configs
│   │   │   │   ├── scheduler/      # Job scheduling
│   │   │   │   ├── ai/             # OpenAI integration
│   │   │   │   ├── exception/      # Exception handlers
│   │   │   │   └── util/           # Utilities
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       ├── application-prod.yml
│   │   │       └── schema.sql
│   │   └── test/
│   ├── pom.xml
│   ├── Dockerfile
│   └── README.md
│
├── pinterest-frontend/             # React + Vite frontend
│   ├── src/
│   │   ├── components/    # React components
│   │   ├── pages/         # Page components
│   │   ├── services/      # API services
│   │   ├── store/         # Zustand stores
│   │   ├── hooks/         # Custom hooks
│   │   ├── utils/         # Utilities
│   │   ├── layouts/       # Layout components
│   │   ├── index.css      # Global styles
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   ├── tailwind.config.js
│   ├── Dockerfile
│   ├── nginx.conf
│   └── README.md
│
├── docker-compose.yml      # Complete stack orchestration
├── .env.example           # Environment variables template
├── .gitignore            # Git ignore rules
└── README.md             # This file
```

## 🚀 Quick Start

### Option 1: Docker Compose (Recommended)

```bash
# Clone repository
git clone <repo-url>
cd "Project Pinterest"

# Copy environment file
cp .env.example .env

# Start entire stack
docker-compose up --build

# Access applications
# Frontend: http://localhost:3000
# Backend API: http://localhost:8080/api/v1
# API Docs: http://localhost:8080/api/v1/docs/ui.html
```

### Option 2: Local Development

**Backend:**
```bash
cd pinterest-backend

# Build
mvn clean install

# Run
mvn spring-boot:run
```

**Frontend:**
```bash
cd pinterest-frontend

# Install dependencies
npm install

# Development server
npm run dev
```

## 📋 Core Features

### 1. User Management
- User registration and authentication
- JWT token-based authorization
- Profile management
- Role-based access control (Admin, User, Moderator)

### 2. Content Generation
- AI-powered content creation using OpenAI GPT-4
- Title generation with SEO optimization
- Description writing with engagement focus
- Hashtag generation for discoverability
- Image prompt generation for designers
- Virality scoring for content ranking
- Duplicate detection

### 3. Pinterest Integration
- OAuth2 authentication with Pinterest
- Multiple account support
- Board management
- Automatic pin posting
- Pin engagement tracking

### 4. Scheduling System
- Calendar-based scheduling interface
- Optimal posting time recommendations
- Automatic retry on failures (up to 3 attempts)
- Status tracking (Pending, Posted, Failed, Cancelled)
- Batch scheduling capabilities

### 5. Analytics Dashboard
- Real-time engagement metrics
- Performance charts (posts, engagement, impressions)
- Top-performing content analysis
- Daily/weekly/monthly reports
- API usage cost tracking
- ROI calculations

### 6. Prompt Engineering
- Custom prompt templates per user
- Global default prompts
- Template versioning
- A/B testing support
- Variable placeholders ({{niche}}, {{topic}}, etc.)

## 🔐 Authentication & Security

### JWT Implementation
```
Access Token: 1 hour expiration
Refresh Token: 7 days expiration
Token Refresh Flow: Automatic token refresh on expiry
```

### Password Security
- BCrypt hashing with strength 12
- Minimum 8 characters required
- Special character validation

### CORS Configuration
- Configured for development (localhost:3000, 5173, 5174)
- Production-ready for domain-specific settings

## 💾 Database Schema

### Core Tables
- **users**: User accounts with authentication info
- **roles**: Role definitions with permissions
- **user_roles**: User-role mapping

### Content Tables
- **generated_content**: AI-generated content with metadata
- **prompt_templates**: Customizable AI prompts
- **pinterest_accounts**: Connected Pinterest accounts

### Operational Tables
- **scheduled_posts**: Post scheduling with status tracking
- **ai_usage_logs**: OpenAI API usage and costs
- **analytics**: Daily/hourly metrics and insights

### Indexes
- Email and username for fast lookups
- User-content relationships
- Status and date-based queries
- Cost tracking queries

## 🤖 AI Integration

### OpenAI API Features
- **Model**: GPT-4-Turbo (configurable)
- **Endpoints**: Chat completion for all content types
- **Usage Tracking**: Token counting and cost calculation
- **Error Handling**: Graceful fallback and retry logic

### Content Generation Process
```
1. User provides niche, topic, style, audience
2. System selects prompt template
3. Template variables are replaced
4. OpenAI generates content
5. Response is parsed and stored
6. Metadata (virality score, keywords) extracted
7. Duplicate detection performed
8. Content ready for scheduling
```

### Cost Calculation
```
Formula: (total_tokens / 1000) × cost_per_1k_tokens
GPT-4 pricing: ~$0.03 per 1K tokens (configurable)
Tracked per user for billing purposes
```

## 📅 Scheduling System

### Components
- **PostPublishingScheduler**: Checks every minute for posts to publish
- **PinterestPostingService**: Handles actual API calls to Pinterest
- **RetryScheduler**: Checks every 5 minutes for failed posts

### Post States
```
PENDING    → Waiting for scheduled time
SCHEDULED  → Ready to publish
POSTED     → Successfully published
FAILED     → All retries exhausted
RETRY      → Retrying after failure
CANCELLED  → Manually cancelled
```

### Retry Logic
```
Max Retries: 3
Retry Delay: 5 minutes between attempts
On Failure: Auto-escalate to manual review after 3 attempts
```

## 📊 API Endpoints

### Authentication
```
POST   /auth/register         - Create new account
POST   /auth/login            - Login and get tokens
POST   /auth/refresh-token    - Refresh access token
```

### Content
```
POST   /content/generate              - Generate new content
GET    /content                       - Get all content (paginated)
GET    /content/niche/{niche}        - Get content by niche
POST   /content/{id}/approve         - Approve content
POST   /content/{id}/reject          - Reject content
```

### Scheduling
```
POST   /scheduler                     - Schedule new post
GET    /scheduler                     - Get scheduled posts
GET    /scheduler/status/{status}    - Get posts by status
DELETE /scheduler/{id}                - Cancel post
PUT    /scheduler/{id}/reschedule    - Change scheduled time
```

### Analytics
```
GET    /analytics                     - Get analytics history
GET    /analytics/latest              - Get latest metrics
GET    /analytics/date?date={date}   - Get metrics for date
```

## 🧪 Testing

### Backend Unit Tests
```bash
cd pinterest-backend
mvn test
```

### Backend Integration Tests
```bash
mvn verify
```

### Frontend Component Tests
```bash
cd pinterest-frontend
npm test
```

## 🚀 Deployment

### Docker Push
```bash
docker build -t your-registry/pinterest-backend:1.0.0 pinterest-backend/
docker push your-registry/pinterest-backend:1.0.0

docker build -t your-registry/pinterest-frontend:1.0.0 pinterest-frontend/
docker push your-registry/pinterest-frontend:1.0.0
```

### Environment Setup
1. Update `.env` with production credentials
2. Set strong `JWT_SECRET` (min 64 characters)
3. Configure database connection details
4. Add OpenAI API key
5. Set CORS origins for production domain

### Cloud Deployment
- AWS ECS: Docker container orchestration
- Azure App Service: Managed platform
- Kubernetes: Container orchestration
- Heroku: Platform as a Service

## 📈 Performance Considerations

### Backend
- Connection pooling (Hikari CP)
- Lazy loading for entities
- Indexed queries
- Batch operations
- Caching with Redis (optional)

### Frontend
- Code splitting with Vite
- Lazy component loading
- Image optimization
- CSS minification
- Gzip compression

### Database
- Proper indexing on frequently queried columns
- Partitioning for large tables (future)
- Query optimization
- Connection pooling

## 🔒 Security Checklist

- [x] Password hashing (BCrypt)
- [x] JWT token validation
- [x] CORS configuration
- [x] SQL injection protection
- [x] XSS protection
- [x] CSRF token support
- [x] Rate limiting ready
- [x] HTTPS ready
- [x] Secure headers configured
- [x] Input validation

## 📞 Support & Documentation

### API Documentation
- **Swagger UI**: http://localhost:8080/api/v1/docs/ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v1/docs/api

### Backend Documentation
- See: `pinterest-backend/README.md`
- Configuration: `src/main/resources/application.yml`
- Schema: `src/main/resources/schema.sql`

### Frontend Documentation
- See: `pinterest-frontend/README.md`
- Components: `src/components/`
- Pages: `src/pages/`

## 🤝 Contributing

1. Create feature branch: `git checkout -b feature/amazing-feature`
2. Commit changes: `git commit -m 'Add amazing feature'`
3. Push to branch: `git push origin feature/amazing-feature`
4. Open Pull Request

### Code Standards
- Backend: Follow Spring Boot best practices
- Frontend: React hooks and functional components
- Database: Normalized schema with proper indexing
- API: RESTful design principles

## 📄 License

Proprietary - All rights reserved

## 🎯 Roadmap

### Phase 1 (Current)
- [x] User authentication
- [x] Content generation
- [x] Post scheduling
- [x] Analytics dashboard

### Phase 2
- [ ] Advanced AI features
- [ ] Influencer collaboration
- [ ] Multi-language support
- [ ] Team workspace

### Phase 3
- [ ] A/B testing framework
- [ ] Content calendar
- [ ] Competitor analysis
- [ ] Custom integrations

## 📊 Metrics

### Development
- **Backend Classes**: 30+
- **API Endpoints**: 20+
- **Database Tables**: 8
- **Frontend Components**: 15+
- **Total Lines of Code**: 5000+

### Performance (Target)
- API Response Time: < 200ms (p95)
- Frontend Load Time: < 2s
- Database Query Time: < 100ms (p95)
- Uptime: 99.9%

## 🐛 Known Issues

None currently - First release version

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- React team for powerful UI library
- OpenAI for GPT-4 API
- Tailwind CSS for styling
- All open-source contributors

## 📞 Contact

- Email: support@pinterestautomation.com
- Issues: GitHub Issues
- Documentation: Project Wiki

---

**Made with ❤️ for content creators**

Version: 1.0.0  
Last Updated: June 2024
