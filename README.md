# ☁️ Weather Microservices System

Java Spring Boot əsaslı Mikroservis Arxitekturası ilə qurulmuş Hava Proqnozu və Xəbərdarlıq Sistemi.

## 📋 Layihə Haqqında

Bu layihə Java kursunun final layihəsi olaraq hazırlanmışdır. Mikroservis arxitekturası prinsiplərinə əsaslanaraq, müasir enterprise səviyyəli texnologiyalardan istifadə edərək qurulmuşdur.

## 🏗️ Arxitektura

Layihə aşağıdakı mikroservislərdən ibarətdir:

```
┌─────────────────┐
│   API Gateway   │  ← İstifadəçi müraciətləri
└────────┬────────┘
         │
    ┌────┴────┐
    │ Eureka  │  ← Service Discovery
    └────┬────┘
         │
    ┌────┴─────────────────────────────┐
    │                                   │
┌───▼───────┐  ┌───────────┐  ┌──────▼──────┐
│   User    │  │  Weather  │  │    Alert    │
│  Service  │  │  Service  │  │   Service   │
└───────────┘  └─────┬─────┘  └──────┬──────┘
                     │                │
                     ▼                ▼
              ┌──────────┐    ┌──────────┐
              │  Redis   │    │ RabbitMQ │
              │  Cache   │    │  Queue   │
              └──────────┘    └──────┬───┘
                                     │
                              ┌──────▼──────────┐
                              │  Notification   │
                              │    Service      │
                              └────────┬────────┘
                                       │
                                  ┌────▼────┐
                                  │  Kafka  │
                                  └─────────┘
```

## 🛠️ Texnologiyalar

### Core Framework
- ☕ **Java 21**
- 🍃 **Spring Boot 3.3.5**
- 🔧 **Maven/Gradle**
- 📦 **Lombok**

### Mikroservis Stack
- 🔍 **Eureka Server** - Service Discovery
- 🚪 **Spring Cloud Gateway** - API Gateway
- 🔗 **OpenFeign** - Declarative REST Client
- 🔐 **Spring Security + JWT** - Authentication

### Verilənlər Bazası
- 🐘 **PostgreSQL** - 3 ayrı DB (User, Weather, Alert)
- 🗄️ **Spring Data JPA / Hibernate**

### Caching & Messaging
- 🔴 **Redis** - Distributed caching
- 🐰 **RabbitMQ** - Message Queue (Alert → Notification)
- 🌊 **Apache Kafka** - Event Streaming

### Monitoring & Documentation
- 📊 **Spring Boot Actuator** - Health checks
- 📖 **Swagger/OpenAPI** - API documentation

### Infrastructure
- 🐳 **Docker & Docker Compose** - Containerization
- 🔧 **Gradle Wrapper** - Build automation

## 📂 Layihə Strukturu

```
Weather/
├── eureka-server/              # Service Discovery
├── api-gateway/                # API Gateway
├── user-service/               # İstifadəçi idarəsi və JWT auth
├── weather-service/            # Hava məlumatı (OpenWeather API)
├── alert-service/              # Xəbərdarlıq qaydaları və scheduler
├── notification-service/       # Bildiriş göndərmə
├── docker-compose.yml          # İnfrastruktur servisləri
├── DOCKER-SETUP.md             # Docker quraşdırma təlimatı
└── README.md                   # Bu fayl
```

## 🚀 Quraşdırma və İşə Salma

### 1️⃣ Tələblər

- **Java 21** və ya daha yuxarı
- **Docker Desktop** (infrastruktur üçün)
- **Git**

### 2️⃣ İnfrastruktur Servisləri

```powershell
# Docker container-lərini işə sal
cd "d:\Java Projects\Weather"
docker-compose up -d

# Statusu yoxla
docker-compose ps
```

Ətraflı təlimat üçün: [DOCKER-SETUP.md](DOCKER-SETUP.md)

### 3️⃣ Mikroservisləri İşə Salma

Hər mikroservisi ayrı terminalda işə salın (ardıcıllıqla):

```powershell
# 1. Eureka Server (Service Discovery)
cd eureka-server
.\gradlew.bat bootRun
# http://localhost:8761

# 2. API Gateway
cd api-gateway
.\gradlew.bat bootRun
# http://localhost:8080

# 3. User Service
cd user-service
.\gradlew.bat bootRun
# http://localhost:8081

# 4. Weather Service
cd weather-service
.\gradlew.bat bootRun
# http://localhost:8082

# 5. Alert Service
cd alert-service
.\gradlew.bat bootRun
# http://localhost:8083

# 6. Notification Service
cd notification-service
.\gradlew.bat bootRun
# http://localhost:8084
```

## 📡 API Endpoints

### User Service (via Gateway)
- `POST /api/v1/auth/register` - Qeydiyyat
- `POST /api/v1/auth/login` - Giriş (JWT token alınır)

### Weather Service
- `GET /api/v1/weather?city={cityName}` - Hava məlumatı
- `DELETE /api/v1/weather/cache?city={cityName}` - Cache təmizləmə

### Saved Cities
- `POST /api/v1/cities` - Şəhər əlavə et
- `GET /api/v1/cities` - Şəhərlərin siyahısı
- `DELETE /api/v1/cities/{id}` - Şəhəri sil

### Alert Rules
- `POST /api/v1/alert-rules` - Xəbərdarlıq qaydası yarat
- `GET /api/v1/alert-rules` - Qaydalarn siyahısı
- `PUT /api/v1/alert-rules/{id}` - Qaydanı yenilə
- `DELETE /api/v1/alert-rules/{id}` - Qaydanı sil

### Alert Logs
- `GET /api/v1/alert-logs?city={cityName}` - Tetiklənmiş xəbərdarlıqlar

## 🔐 Authentication

JWT token ilə qorunan endpoint-lərə müraciət:

```bash
# 1. Login edib token al
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'

# 2. Token-i header-də göndər
curl -X GET http://localhost:8080/api/v1/weather?city=Baku \
  -H "Authorization: Bearer {token}"
```

## 📊 Monitoring

- **Eureka Dashboard**: http://localhost:8761
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **API Documentation**: http://localhost:8080/swagger-ui.html

## 🧪 Test

```powershell
# Bütün testləri işlət
.\gradlew.bat test

# Konkret servis üçün
cd weather-service
.\gradlew.bat test
```

## 🏛️ Design Patterns

- **API Gateway Pattern** - Vahid giriş nöqtəsi
- **Service Registry Pattern** - Eureka ilə service discovery
- **Circuit Breaker Pattern** - Fault tolerance
- **Database per Service** - Hər servisin öz DB-si
- **Event-Driven Architecture** - Kafka və RabbitMQ
- **CQRS** - Command Query Responsibility Segregation
- **Repository Pattern** - Data access abstraction
- **DTO Pattern** - Data transfer objects
- **Builder Pattern** - Object construction (Lombok)

## 🛡️ Security

- JWT token-based authentication
- Stateless sessions
- Password encryption (BCrypt)
- CORS configuration
- Input validation
- SQL injection protection (JPA)

## 📈 Genişləndirmə Mümkünlükləri

- [ ] Kubernetes deployment
- [ ] ELK Stack (Elasticsearch, Logstash, Kibana) logging
- [ ] Prometheus + Grafana monitoring
- [ ] Rate limiting
- [ ] Email/SMS bildirişləri
- [ ] Multiple language support
- [ ] Mobile app integration

## 👨‍💻 Müəllif

**Ayxan** - Java Backend Developer

## 📝 Lisenziya

Bu layihə təhsil məqsədilə hazırlanmışdır.

---

**Qeyd:** Bu layihə Java Microservices arxitekturasının nümayişi üçün hazırlanmışdır. Production istifadəsi üçün əlavə security və monitoring tədbirləri lazımdır.
