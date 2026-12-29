# 🐳 Docker Infrastruktur Quraşdırılması

## 📋 Tələblər

Kompütərinizdə Docker Desktop quraşdırılmış olmalıdır:
- **Windows:** [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop/)
- **Linux/Mac:** Docker Engine və Docker Compose

## 🚀 İnfrastrukturun İşə Salınması

### 1️⃣ Docker Compose ilə bütün servisləri başlatmaq

```powershell
# Docker Compose faylını yoxlayın
docker-compose config

# Bütün servisləri background-da başlatın
docker-compose up -d

# Logları izləyin (istəyə bağlı)
docker-compose logs -f
```

### 2️⃣ Servislərin vəziyyətini yoxlamaq

```powershell
# Bütün container-lərin statusunu görün
docker-compose ps

# Konkret servisin loglarını görün
docker-compose logs postgres-user-db
docker-compose logs redis
docker-compose logs rabbitmq
docker-compose logs kafka
```

### 3️⃣ Servisləri dayandırmaq

```powershell
# Bütün servisləri dayandır (data saxlanılır)
docker-compose stop

# Servisləri tamamilə silmək (data saxlanılır)
docker-compose down

# Servisləri VƏ verilənləri silmək (DİQQƏTLİ!)
docker-compose down -v
```

## 🔗 Servis URL-ləri və Portlar

| Servis | Host | Port | UI/Dashboard |
|--------|------|------|--------------|
| **PostgreSQL - User DB** | localhost | 5432 | - |
| **PostgreSQL - Weather DB** | localhost | 5433 | - |
| **PostgreSQL - Alert DB** | localhost | 5434 | - |
| **Redis** | localhost | 6379 | - |
| **RabbitMQ** | localhost | 5672 | http://localhost:15672 (guest/guest) |
| **Kafka** | localhost | 9092 | - |
| **Zookeeper** | localhost | 2181 | - |

## 🧪 Servisləri Test Etmək

### PostgreSQL Əlaqə Testi

```powershell
# User DB
docker exec -it weather-postgres-user psql -U postgres -d user_db

# Weather DB
docker exec -it weather-postgres-weather psql -U postgres -d weather_db

# Alert DB
docker exec -it weather-postgres-alert psql -U postgres -d alert_db
```

PostgreSQL shell-də:
```sql
-- Cədvəlləri görmək
\dt

-- Çıxmaq
\q
```

### Redis Əlaqə Testi

```powershell
# Redis CLI-ya daxil olmaq
docker exec -it weather-redis redis-cli

# Redis içində:
ping
# Cavab: PONG

# Cache-lənmiş key-ləri görmək
keys *

# Çıxmaq
exit
```

### RabbitMQ İdarəetmə Paneli

Brauzer açın və daxil olun:
- URL: http://localhost:15672
- Username: `guest`
- Password: `guest`

Burada queue-ları, exchange-ləri və mesajları görə bilərsiniz.

### Kafka Topic-lərini Yoxlamaq

```powershell
# Kafka container-ə daxil olmaq
docker exec -it weather-kafka bash

# Topic-ləri görmək
kafka-topics --list --bootstrap-server localhost:9092

# Topic yaratmaq (test üçün)
kafka-topics --create --topic test-topic --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# Topic-ə mesaj göndərmək
kafka-console-producer --topic test-topic --bootstrap-server localhost:9092
# Mesaj yazın və Enter basın, çıxmaq üçün Ctrl+C

# Topic-dən mesaj oxumaq
kafka-console-consumer --topic test-topic --from-beginning --bootstrap-server localhost:9092
```

## 🐛 Problem Həlləri

### Problem 1: Port artıq istifadədədir

```
Error: Bind for 0.0.0.0:5432 failed: port is already allocated
```

**Həll:**
```powershell
# Portun hansı proses tərəfindən istifadə edildiyini yoxlayın
netstat -ano | findstr :5432

# Prosesi dayandırın (PID-i əvəz edin)
taskkill /PID <PID> /F

# Və ya docker-compose.yml-də portu dəyişdirin
# məsələn: "5435:5432"
```

### Problem 2: Container başlamır

```powershell
# Container loglarını yoxlayın
docker-compose logs <service-name>

# Container-i yenidən başlatın
docker-compose restart <service-name>

# Tamamilə yenidən qur
docker-compose down
docker-compose up -d
```

### Problem 3: Volume-lər problemli

```powershell
# Volume-ləri siyahıya alın
docker volume ls

# Konkret volume-u silin
docker volume rm weather_postgres-user-data

# Bütün istifadə olunmayan volume-ləri silin
docker volume prune
```

### Problem 4: Kafka başlamır

Kafka Zookeeper-dən asılıdır. Əmin olun ki:
1. Zookeeper əvvəl başlayıb (healthcheck keçir)
2. Kafka environment variables düzgün konfiqurasiya olunub

```powershell
# Zookeeper-i yoxlayın
docker-compose logs zookeeper

# Kafka-nı ayrıca başlatın
docker-compose up -d zookeeper
# 10 saniyə gözləyin
docker-compose up -d kafka
```

## 📊 Resursların İzlənməsi

```powershell
# Container-lərin CPU və Memory istifadəsi
docker stats

# Konkret container üçün
docker stats weather-postgres-user
```

## 🧹 Təmizləmə

```powershell
# Dayandırılmış bütün container-ləri silmək
docker container prune

# İstifadə olunmayan bütün image-ləri silmək
docker image prune -a

# İstifadə olunmayan bütün volume-ləri silmək
docker volume prune

# Hər şeyi təmizləmək (DİQQƏTLİ!)
docker system prune -a --volumes
```

## 🔄 Yenidən Quraşdırma

Əgər hər şeyi sıfırdan başlatmaq istəyirsinizsə:

```powershell
# 1. Hər şeyi dayandırıb sil
docker-compose down -v

# 2. Docker cache-i təmizlə
docker system prune -f

# 3. Yenidən başlat
docker-compose up -d

# 4. Logları izlə
docker-compose logs -f
```

## ✅ Uğurlu Quraşdırma Yoxlaması

Bütün servislər düzgün işləyirsə, bu komanda hər servis üçün `healthy` statusu göstərməlidir:

```powershell
docker-compose ps
```

Çıxış:
```
NAME                      STATUS
weather-kafka             Up (healthy)
weather-postgres-alert    Up (healthy)
weather-postgres-user     Up (healthy)
weather-postgres-weather  Up (healthy)
weather-rabbitmq          Up (healthy)
weather-redis             Up (healthy)
weather-zookeeper         Up (healthy)
```

Hamısı `healthy` statusundadırsa, infrastruktur hazırdır! 🎉
