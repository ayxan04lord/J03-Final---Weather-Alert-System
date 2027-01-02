# ☁️ Weather Microservices System

**Enterprise-Level Weather Forecast & Alert System** built with Java Spring Boot and Microservice Architecture.

> Java Final Project - Microservices Architecture with Modern Cloud-Native Technologies

---

## 📋 Project Overview

This project demonstrates a **production-ready microservices architecture** using Java Spring Boot ecosystem. It implements a weather monitoring system with real-time alerts, distributed caching, event streaming, and service discovery.

### 🎯 Key Features

- ✅ **Microservice Architecture** - Independent, scalable services
- ✅ **Service Discovery** - Eureka Server for dynamic service registration
- ✅ **API Gateway** - Single entry point with routing and load balancing
- ✅ **JWT Authentication** - Secure token-based authentication
- ✅ **Distributed Caching** - Redis for performance optimization
- ✅ **Message Queue** - RabbitMQ for async communication
- ✅ **Event Streaming** - Apache Kafka for real-time events
- ✅ **External API Integration** - OpenWeatherMap API
- ✅ **Scheduled Tasks** - Automated alert rule evaluation
- ✅ **API Documentation** - Swagger/OpenAPI for all services
- ✅ **Health Monitoring** - Spring Boot Actuator endpoints
- ✅ **Containerization** - Docker & Docker Compose

---

## 🏗️ Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                      CLIENT REQUESTS                        │
└───────────────────────────┬─────────────────────────────────┘
                            │
                    ┌───────▼────────┐
                    │  API Gateway   │  Port 8080
                    │  (Routing &    │
                    │   Security)    │
                    └───────┬────────┘
                            │
                    ┌───────▼────────┐
                    │ Eureka Server  │  Port 8761
                    │   (Service     │
                    │   Discovery)   │
                    └───────┬────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐  ┌───────▼────────┐  ┌──────▼───────┐
│  User Service  │  │Weather Service │  │Alert Service │
│   Port 8081    │  │   Port 8082    │  │  Port 8083   │
│                │  │                │  │              │
│ • Registration │  │ • Weather Data │  │ • Rules      │
│ • Login/JWT    │  │ • Redis Cache  │  │ • Scheduler  │
│ • PostgreSQL   │  │ • Saved Cities │  │ • RabbitMQ   │
└────────────────┘  └────────┬───────┘  └──────┬───────┘
                             │                  │
                    ┌────────▼──────────┐      │
                    │      Redis        │      │
                    │   (Cache Layer)   │      │
                    │   Port 6379       │      │
                    └───────────────────┘      │
                                               │
                                    ┌──────────▼──────────┐
                                    │     RabbitMQ        │
                                    │  (Message Queue)    │
                                    │   Port 5672/15672   │
                                    └──────────┬──────────┘
                                               │
                                    ┌──────────▼──────────┐
                                    │  Notification Svc   │
                                    │    Port 8084        │
                                    │                     │
                                    │ • RabbitMQ Consumer │
                                    │ • Kafka Producer    │
                                    │ • Notifications     │
                                    └──────────┬──────────┘
                                               │
                                    ┌──────────▼──────────┐
                                    │   Apache Kafka      │
                                    │ (Event Streaming)   │
                                    │    Port 9092        │
                                    └─────────────────────┘

                        ┌────────────────────┐
                        │  3x PostgreSQL DBs │
                        │  • user_db (5435)  │
                        │  • weather_db(5433)│
                        │  • alert_db (5434) │
                        └────────────────────┘
```

---

## 🛠️ Technology Stack

### Backend & Framework
| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 21 | Programming Language |
| Spring Boot | 3.3.5 | Application Framework |
| Spring Cloud | 2023.0.3 | Microservices Framework |
| Gradle | 8.5+ | Build Automation |
| Lombok | Latest | Code Generation |

### Microservices Stack
| Technology | Purpose |
|------------|---------|
| Eureka Server | Service Discovery & Registration |
| Spring Cloud Gateway | API Gateway, Routing, Load Balancing |
| OpenFeign | Declarative REST Client |
| Spring Security + JWT | Authentication & Authorization |

### Data Layer
| Technology | Version | Purpose |
|------------|---------|---------|
| PostgreSQL | 16-alpine | Relational Database (3 instances) |
| Spring Data JPA | Latest | ORM & Data Access |
| Hibernate | Latest | JPA Implementation |

### Caching & Messaging
| Technology | Version | Purpose |
|------------|---------|---------|
| Redis | 7-alpine | Distributed Cache (5min TTL) |
| RabbitMQ | 3.13-management | Message Queue (Alerts) |
| Apache Kafka | 7.6.0 | Event Streaming Platform |
| Zookeeper | 7.6.0 | Kafka Coordination |

### Monitoring & Documentation
| Technology | Purpose |
|------------|---------|
| Spring Boot Actuator | Health Checks, Metrics |
| Swagger/OpenAPI (SpringDoc) | Interactive API Documentation |
| Eureka Dashboard | Service Registry Visualization |

### Infrastructure
| Technology | Purpose |
|------------|---------|
| Docker | Containerization |
| Docker Compose | Multi-container Orchestration |

### External APIs
| Service | Purpose |
|---------|---------|
| OpenWeatherMap API | Real-time Weather Data |

---

## 📂 Project Structure

```
Weather/
├── 📁 eureka-server/              # Service Discovery (8761)
│   └── Service registry and dashboard
│
├── 📁 api-gateway/                # API Gateway (8080)
│   └── Routing, load balancing, CORS
│
├── 📁 user-service/               # User Management (8081)
│   ├── User registration & authentication
│   ├── JWT token generation & validation
│   └── PostgreSQL: user_db (port 5435)
│
├── 📁 weather-service/            # Weather Data (8082)
│   ├── OpenWeather API integration
│   ├── Redis caching (5min TTL)
│   ├── Saved cities management
│   └── PostgreSQL: weather_db (port 5433)
│
├── 📁 alert-service/              # Alert Rules (8083)
│   ├── Alert rule CRUD operations
│   ├── Scheduled rule evaluation (every 5 min)
│   ├── RabbitMQ message producer
│   ├── Alert condition types (temp, humidity, wind, rain)
│   └── PostgreSQL: alert_db (port 5434)
│
├── 📁 notification-service/       # Notifications (8084)
│   ├── RabbitMQ consumer
│   ├── Kafka producer
│   ├── Notification processing (email/SMS ready)
│   └── Event publishing to Kafka
│
├── 📄 docker-compose.yml          # Infrastructure services
├── 📄 test-data.ps1               # Test data generation script
├── 📄 DOCKER-SETUP.md             # Docker setup guide
└── 📄 README.md                   # This file
```

---

## 🚀 Getting Started

### Prerequisites

Before starting, ensure you have:

- ✅ **Java 21** or higher ([Download](https://adoptium.net/))
- ✅ **Docker Desktop** ([Download](https://www.docker.com/products/docker-desktop/))
- ✅ **Git** ([Download](https://git-scm.com/))
- ✅ **OpenWeatherMap API Key** (Free) - [Get yours here](https://openweathermap.org/api)

### Installation Steps

#### 1️⃣ Clone Repository

```bash
git clone <your-repo-url>
cd Weather
```

#### 2️⃣ Configure OpenWeatherMap API

Create `.env` file in the root directory:

```bash
# Copy from example
copy .env.example .env

# Edit and add your API key
OPENWEATHER_API_KEY=your_actual_api_key_here
```

Or set directly in `weather-service/src/main/resources/application.yml`:

```yaml
weather:
  api:
    key: your_actual_api_key_here
```

#### 3️⃣ Start Infrastructure Services

```powershell
# Start PostgreSQL, Redis, RabbitMQ, Kafka, Zookeeper
docker-compose up -d

# Verify all containers are healthy
docker-compose ps
```

Expected output:
```
NAME                    STATUS
weather-postgres-user   Up (healthy)
weather-postgres-weather Up (healthy)
weather-postgres-alert  Up (healthy)
weather-redis           Up (healthy)
weather-rabbitmq        Up (healthy)
weather-kafka           Up (healthy)
weather-zookeeper       Up (healthy)
```

#### 4️⃣ Start Microservices

Start each service **in order** (each in separate terminal):

```powershell
# 1. Eureka Server (must start first)
cd eureka-server
.\gradlew.bat bootRun
# Wait for: "Started EurekaServerApplication"
# Dashboard: http://localhost:8761

# 2. API Gateway
cd api-gateway
.\gradlew.bat bootRun
# Wait for registration in Eureka

# 3. User Service
cd user-service
.\gradlew.bat bootRun

# 4. Weather Service
cd weather-service
.\gradlew.bat bootRun

# 5. Alert Service
cd alert-service
.\gradlew.bat bootRun

# 6. Notification Service
cd notification-service
.\gradlew.bat bootRun
```

**Startup Time:** ~2-3 minutes total

#### 5️⃣ Verify Services

Check Eureka Dashboard: http://localhost:8761

You should see all 5 services registered:
- API-GATEWAY
- USER-SERVICE
- WEATHER-SERVICE
- ALERT-SERVICE
- NOTIFICATION-SERVICE

#### 6️⃣ Generate Test Data

```powershell
# Run automated test data script
.\test-data.ps1
```

This will create:
- ✅ Test user: `ayxan` / `password123`
- ✅ 5 cities: Baku, London, New York, Tokyo, Istanbul
- ✅ 6 alert rules with various conditions
- ✅ JWT token for API testing

---

## 📡 API Endpoints

### 🔐 Authentication (User Service)

#### Register New User
```http
POST http://localhost:8081/api/v1/auth/register
Content-Type: application/json

{
  "username": "ayxan",
  "password": "password123",
  "email": "ayxan@weather.az",
  "fullName": "Ayxan Aliyev"
}
```

#### Login
```http
POST http://localhost:8081/api/v1/auth/login
Content-Type: application/json

{
  "username": "ayxan",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGc...",
  "type": "Bearer",
  "userId": 1,
  "username": "ayxan",
  "email": "ayxan@weather.az",
  "role": "USER"
}
```

### 🌦️ Weather Data (Weather Service)

#### Get Current Weather
```http
GET http://localhost:8082/api/v1/weather?city=Baku
Authorization: Bearer {your_jwt_token}

Response:
{
  "cityName": "Baku",
  "temperature": 12.5,
  "feelsLike": 10.2,
  "tempMin": 11.0,
  "tempMax": 14.0,
  "pressure": 1013,
  "humidity": 65,
  "windSpeed": 5.5,
  "description": "clear sky",
  "icon": "01d"
}
```

#### Clear Cache for City
```http
DELETE http://localhost:8082/api/v1/weather/cache?city=Baku
Authorization: Bearer {your_jwt_token}
```

### 🏙️ Saved Cities (Weather Service)

#### Add City
```http
POST http://localhost:8082/api/v1/cities
Authorization: Bearer {your_jwt_token}
Content-Type: application/json

{
  "cityName": "Baku"
}
```

#### List All Cities
```http
GET http://localhost:8082/api/v1/cities
Authorization: Bearer {your_jwt_token}
```

#### Delete City
```http
DELETE http://localhost:8082/api/v1/cities/{id}
Authorization: Bearer {your_jwt_token}
```

### 🚨 Alert Rules (Alert Service)

#### Create Alert Rule
```http
POST http://localhost:8083/api/v1/alert-rules
Authorization: Bearer {your_jwt_token}
Content-Type: application/json

{
  "cityName": "Baku",
  "conditionType": "TEMPERATURE_ABOVE",
  "thresholdValue": 25.0,
  "active": true
}
```

**Available Condition Types:**
- `TEMPERATURE_ABOVE` - Trigger when temp > threshold
- `TEMPERATURE_BELOW` - Trigger when temp < threshold
- `HUMIDITY_ABOVE` - Trigger when humidity > threshold
- `HUMIDITY_BELOW` - Trigger when humidity < threshold
- `WIND_SPEED_ABOVE` - Trigger when wind speed > threshold
- `RAIN_DETECTED` - Trigger when rain is detected

#### List All Rules
```http
GET http://localhost:8083/api/v1/alert-rules
Authorization: Bearer {your_jwt_token}
```

#### Update Rule
```http
PUT http://localhost:8083/api/v1/alert-rules/{id}
Authorization: Bearer {your_jwt_token}
Content-Type: application/json

{
  "thresholdValue": 30.0,
  "active": false
}
```

#### Delete Rule
```http
DELETE http://localhost:8083/api/v1/alert-rules/{id}
Authorization: Bearer {your_jwt_token}
```

### 📋 Alert Logs (Alert Service)

#### Get Triggered Alerts
```http
GET http://localhost:8083/api/v1/alert-logs?city=Baku
Authorization: Bearer {your_jwt_token}
```

---

## 🔗 Service URLs

### Application Services
| Service | URL | Purpose |
|---------|-----|---------|
| API Gateway | http://localhost:8080 | Main entry point |
| Eureka Dashboard | http://localhost:8761 | Service registry |
| User Service | http://localhost:8081 | Direct access |
| Weather Service | http://localhost:8082 | Direct access |
| Alert Service | http://localhost:8083 | Direct access |
| Notification Service | http://localhost:8084 | Direct access |

### Swagger Documentation
| Service | Swagger UI |
|---------|------------|
| User Service | http://localhost:8081/swagger-ui.html |
| Weather Service | http://localhost:8082/swagger-ui.html |
| Alert Service | http://localhost:8083/swagger-ui.html |
| Notification Service | http://localhost:8084/swagger-ui.html |

### Infrastructure
| Service | URL | Credentials |
|---------|-----|-------------|
| RabbitMQ Management | http://localhost:15672 | guest / guest |
| PostgreSQL (user_db) | localhost:5435 | postgres / postgres |
| PostgreSQL (weather_db) | localhost:5433 | postgres / postgres |
| PostgreSQL (alert_db) | localhost:5434 | postgres / postgres |
| Redis | localhost:6379 | (no auth) |
| Kafka | localhost:9092 | (no auth) |

---

## 🔄 Data Flow Examples

### 1️⃣ Weather Query Flow
```
Client Request
    ↓
API Gateway (8080) → Routing
    ↓
Weather Service (8082)
    ↓
Check Redis Cache
    ├─ Cache HIT → Return cached data
    └─ Cache MISS → Call OpenWeather API
                      ↓
                   Cache result (5min TTL)
                      ↓
                   Return to client
```

### 2️⃣ Alert Processing Flow
```
Scheduler (every 5 min)
    ↓
Alert Service → Fetch active rules
    ↓
For each rule:
    ├─ Query Weather Service
    ├─ Evaluate condition
    └─ If triggered:
        ├─ Save to alert_log table
        └─ Send message to RabbitMQ
            ↓
        RabbitMQ Queue: "weather.alert.queue"
            ↓
        Notification Service → Consume message
            ├─ Process notification (Email/SMS/Push)
            └─ Publish event to Kafka
                ↓
            Kafka Topic: "weather-alerts-topic"
                ↓
            Analytics / Monitoring / Audit
```

### 3️⃣ Authentication Flow
```
1. User Register/Login
    ↓
User Service → Generate JWT token
    ↓
Return token to client
    ↓
2. Protected API Call
    ↓
Client sends: Authorization: Bearer {token}
    ↓
API Gateway / Service → Validate JWT
    ├─ Valid → Process request
    └─ Invalid → Return 401 Unauthorized
```

---

## 🧪 Testing

### Manual Testing with cURL

```powershell
# 1. Register
$body = '{"username":"test","password":"test123","email":"test@test.com","fullName":"Test User"}'
$response = Invoke-RestMethod -Uri "http://localhost:8081/api/v1/auth/register" -Method Post -Body $body -ContentType "application/json"
$token = $response.token

# 2. Get Weather
$headers = @{"Authorization"="Bearer $token"}
Invoke-RestMethod -Uri "http://localhost:8082/api/v1/weather?city=Baku" -Headers $headers

# 3. Create Alert
$alert = '{"cityName":"Baku","conditionType":"TEMPERATURE_ABOVE","thresholdValue":25.0,"active":true}'
Invoke-RestMethod -Uri "http://localhost:8083/api/v1/alert-rules" -Method Post -Headers $headers -Body $alert -ContentType "application/json"
```

### Automated Test Script

```powershell
# Generate test data automatically
.\test-data.ps1
```

### Unit & Integration Tests

```powershell
# Run all tests
.\gradlew.bat test

# Run tests for specific service
cd user-service
.\gradlew.bat test
```

---

## 🏛️ Design Patterns

| Pattern | Implementation | Purpose |
|---------|----------------|---------|
| **API Gateway** | Spring Cloud Gateway | Single entry point, routing |
| **Service Registry** | Eureka Server | Dynamic service discovery |
| **Circuit Breaker** | Resilience4j (optional) | Fault tolerance |
| **Database per Service** | 3 PostgreSQL instances | Data isolation |
| **Event-Driven** | Kafka + RabbitMQ | Async communication |
| **CQRS** | Separate read/write paths | Scalability |
| **Repository** | Spring Data JPA | Data access abstraction |
| **DTO** | Request/Response objects | Data transfer |
| **Builder** | Lombok @Builder | Object construction |
| **Singleton** | Spring Beans | Resource management |
| **Strategy** | Alert condition types | Algorithm selection |

---

## 🛡️ Security Features

- ✅ **JWT Token Authentication** - Stateless, secure
- ✅ **BCrypt Password Encryption** - Industry standard
- ✅ **CORS Configuration** - Cross-origin protection
- ✅ **Input Validation** - Bean Validation API
- ✅ **SQL Injection Protection** - JPA/Hibernate
- ✅ **Environment Variables** - Sensitive data protection
- ✅ **HTTPS Ready** - Production deployment

---

## 📊 Monitoring & Observability

### Health Checks
All services expose Actuator endpoints:
```
http://localhost:808x/actuator/health
http://localhost:808x/actuator/info
http://localhost:808x/actuator/metrics
```

### Service Registry
Monitor all registered services:
```
http://localhost:8761
```

### Message Queue
RabbitMQ Management UI:
```
http://localhost:15672 (guest/guest)
```

### Kafka Monitoring
```powershell
# List topics
docker exec -it weather-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Describe topic
docker exec -it weather-kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic weather-alerts-topic

# Consume messages
docker exec -it weather-kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic weather-alerts-topic --from-beginning
```

---

## 🔧 Configuration

### Application Profiles

Each service supports Spring profiles:

```yaml
# application.yml
spring:
  profiles:
    active: dev  # dev, prod, test
```

### Environment Variables

Create `.env` file:
```bash
# OpenWeatherMap
OPENWEATHER_API_KEY=your_api_key

# Database
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

# RabbitMQ
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest

# JWT
JWT_SECRET=your_secret_key
JWT_EXPIRATION_MS=86400000
```

---

## 🚀 Deployment

### Docker Deployment

```bash
# Build all services
./gradlew.bat clean build

# Start all containers
docker-compose up -d

# Scale services
docker-compose up -d --scale weather-service=3
```

### Kubernetes Deployment

```bash
# Coming soon - K8s manifests
kubectl apply -f k8s/
```

---

## 📈 Performance Optimization

- ✅ **Redis Caching** - 5 minute TTL for weather data
- ✅ **Connection Pooling** - HikariCP for databases
- ✅ **Lazy Loading** - JPA relationships
- ✅ **Pagination** - Large dataset handling
- ✅ **Async Processing** - RabbitMQ for alerts
- ✅ **Load Balancing** - API Gateway + Eureka

---

## 🔮 Future Enhancements

- [ ] Kubernetes deployment manifests
- [ ] Distributed tracing (Zipkin/Sleuth)
- [ ] Centralized logging (ELK Stack)
- [ ] Prometheus + Grafana monitoring
- [ ] Rate limiting (Bucket4j)
- [ ] Email/SMS notifications (SendGrid, Twilio)
- [ ] WebSocket real-time updates
- [ ] Mobile app integration
- [ ] Multi-language support (i18n)
- [ ] GraphQL API
- [ ] OAuth2 social login

---

## 🤝 Contributing

This is an educational project. Contributions are welcome!

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

This project is for educational purposes as part of Java course final project.

---

## 👨‍💻 Author

**Ayxan Aliyev**
- Java Backend Developer
- Microservices Enthusiast

---

## 🙏 Acknowledgments

- Spring Boot Team for excellent framework
- OpenWeatherMap for free API access
- Docker for containerization
- Confluence community for Kafka
- RabbitMQ team for messaging platform

---

## 📞 Support

For questions or issues:
- 📧 Email: ayxan@weather.az
- 🐛 Issues: [GitHub Issues](your-repo-url/issues)
- 📚 Wiki: [Project Wiki](your-repo-url/wiki)

---

<div align="center">

**⭐ Star this repo if you found it helpful!**

Made with ❤️ using Java & Spring Boot

</div>
