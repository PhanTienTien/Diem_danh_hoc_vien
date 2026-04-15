# Hê thô'ng Setup Guide

## Câ'u hình Environment Variables

### 1. Tô' file .env

Sao chép file `.env.example` thành `.env` và câ'u hình các thông tin:

```bash
cp .env.example .env
```

### 2. Chinh sua file .env

```env
# Database Configuration
DB_URL=jdbc:mysql://localhost:3306/cat_ngoi
DB_USERNAME=root
DB_PASSWORD=Tien@260704

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# Mail Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=pttien017@gmail.com
MAIL_PASSWORD=hfbwvtzvwgvligho

# JWT Configuration
JWT_SECRET=my-super-secret-key-my-super-secret-key-123456
JWT_ACCESS_EXPIRATION=3600
JWT_REFRESH_EXPIRATION=604800

# Server Configuration
SERVER_PORT=8080

# OTP Configuration
OTP_TTL=300
OTP_LENGTH=6
```

## Database Setup

### 1. Tô' database MySQL

```sql
CREATE DATABASE cat_ngoi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Kiê'm tra connection

```bash
mysql -u root -p cat_ngoi
```

## Redis Setup

### 1. Ca'i dat Redis

**Windows:**
```bash
# Download Redis for Windows
# Ho? su dung WSL2
```

**Linux:**
```bash
sudo apt update
sudo apt install redis-server
sudo systemctl start redis
sudo systemctl enable redis
```

### 2. Kiê'm tra Redis

```bash
redis-cli ping
# Expected response: PONG
```

## Build và Run

### 1. Build project

```bash
mvn clean install
```

### 2. Run application

```bash
cd application
mvn spring-boot:run
```

### 3. Hoac su dung command

```bash
java -jar application/target/application-0.0.1-SNAPSHOT.jar
```

## Testing

### 1. Kiê'm tra server

```bash
curl http://localhost:8080/api/auth/login
```

### 2. Test login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password"
  }'
```

## Security Notes

### 1. File .env

- **KHÔNG** bao gi` push file `.env` lên Git
- Luôn giu file `.env` trong `.gitignore`
- Chia se file `.env.example` cho team

### 2. Production

- Su dung environment variables thuc te
- Khong hardcode passwords
- Su dung secrets management (AWS Secrets Manager, HashiCorp Vault)

## Troubleshooting

### 1. Database connection failed

```bash
# Kiê'm tra MySQL service
sudo systemctl status mysql

# Kiê'm tra connection
mysql -u root -p -h localhost cat_ngoi
```

### 2. Redis connection failed

```bash
# Kiê'm tra Redis service
sudo systemctl status redis

# Test connection
redis-cli -h localhost -p 6379 ping
```

### 3. Email not working

- Kiê'm tra SMTP credentials
- Enable "Less secure apps" trong Gmail
- Hoac su dung App Password

### 4. JWT errors

- Kiê'm tra JWT secret length (minimum 256 bits)
- Verify environment variables loaded correctly

## Environment Variables Reference

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | Database JDBC URL | `jdbc:mysql://localhost:3306/cat_ngoi` |
| `DB_USERNAME` | Database username | `root` |
| `DB_PASSWORD` | Database password | - |
| `REDIS_HOST` | Redis server host | `localhost` |
| `REDIS_PORT` | Redis server port | `6379` |
| `MAIL_HOST` | SMTP server host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP server port | `587` |
| `MAIL_USERNAME` | Email username | - |
| `MAIL_PASSWORD` | Email password/App Password | - |
| `JWT_SECRET` | JWT signing secret | - |
| `JWT_ACCESS_EXPIRATION` | Access token TTL (seconds) | `3600` |
| `JWT_REFRESH_EXPIRATION` | Refresh token TTL (seconds) | `604800` |
| `SERVER_PORT` | Application port | `8080` |
| `OTP_TTL` | OTP TTL (seconds) | `300` |
| `OTP_LENGTH` | OTP length | `6` |

## Development Tips

### 1. Hot reload

Su dung Spring Boot DevTools cho auto-reload khi thay doi code.

### 2. Debug logging

```yaml
logging:
  level:
    com.tientien: DEBUG
    org.springframework.security: DEBUG
```

### 3. Profile-specific configs

```bash
# Development
java -jar -Dspring.profiles.active=dev app.jar

# Production
java -jar -Dspring.profiles.active=prod app.jar
```

## Production Deployment

### 1. Environment Variables

Set environment variables trong production:

```bash
export DB_URL=jdbc:mysql://prod-db:3306/cat_ngoi
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
# ... other variables
```

### 2. Docker

```dockerfile
FROM openjdk:17-jre-slim
COPY application/target/application-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### 3. Security

- Su dung HTTPS
- Configure firewall
- Monitor logs
- Regular security updates
