# Pinterest Automation Platform - Frontend

Modern React + Vite frontend for AI-powered Pinterest automation SaaS platform.

## 🚀 Features

- **Modern UI**: Dark theme with glassmorphism design
- **Responsive**: Mobile-first responsive design
- **Real-time Analytics**: Interactive charts and dashboards
- **AI Integration**: Seamless OpenAI content generation
- **Post Scheduling**: Visual calendar and queue management
- **Performance**: Optimized builds with code splitting

## 🛠️ Tech Stack

- **React 18.2**: UI library
- **Vite 5.0**: Build tool
- **React Router 6**: Client-side routing
- **Axios**: HTTP client
- **Chart.js**: Data visualization
- **Tailwind CSS**: Styling
- **Zustand**: State management
- **Lucide Icons**: Icon library

## 📋 Prerequisites

- Node.js 18+
- npm or yarn

## 🏗️ Project Structure

```
src/
├── components/        # Reusable components
├── pages/            # Page components
├── services/         # API services
├── store/            # Zustand stores
├── hooks/            # Custom hooks
├── utils/            # Utility functions
├── layouts/          # Layout components
├── index.css         # Global styles
└── App.jsx           # Main app component
```

## 📦 Installation

```bash
# Install dependencies
npm install

# Development
npm run dev

# Production build
npm run build

# Preview build
npm run preview
```

## 🌍 Environment Variables

Create `.env` file:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

## 🚀 Running with Docker

```bash
docker build -t pinterest-frontend:latest .
docker run -p 3000:3000 pinterest-frontend:latest
```

## 📚 API Integration

All API calls go through `src/services/api.js` with:
- Automatic JWT token injection
- Token refresh handling
- Error handling

## 🎨 Styling

- Global styles: `src/index.css`
- Tailwind config: `tailwind.config.js`
- CSS Variables for theming

## 🔐 Authentication

- JWT tokens stored in localStorage
- Auto token refresh on expiry
- Protected routes with ProtectedRoute component

## 🧩 Components

- **Toast**: Notifications
- **LoadingSpinner**: Loading state
- **Modal**: Modal dialogs
- **Avatar**: User avatars
- **Skeleton**: Loading placeholders

## 📊 State Management

Using Zustand for stores:
- `useAuthStore`: Authentication state
- `useContentStore`: Content state
- `useSchedulerStore`: Scheduler state
- `useAnalyticsStore`: Analytics state

## 🔧 Development Tips

1. **Hot Reload**: Changes auto-reload in development
2. **API Proxy**: Vite proxies `/api` to backend
3. **Responsive**: Test on multiple screen sizes
4. **Accessibility**: Use semantic HTML

## 🚨 Error Handling

- Global error handler in API interceptor
- Toast notifications for user feedback
- Graceful fallbacks for failed operations

## 📈 Performance

- Code splitting with dynamic imports
- Image optimization
- Lazy component loading
- Efficient re-renders with React

## 🔒 Security

- XSS protection via React
- CSRF token in headers
- Secure localStorage usage
- HTTPS ready

---

**Last Updated**: June 2024
**Version**: 1.0.0
