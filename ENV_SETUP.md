# Environment Variables Setup

## Required Environment Variables

### Database Configuration
- `DB_URL`: PostgreSQL connection URL
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password

### JWT Configuration
- `JWT_SECRET`: Secret key for JWT token signing (MUST be at least 256 bits)
- `JWT_EXPIRATION`: Token expiration time in milliseconds (default: 86400000 = 24 hours)

### Application Configuration
- `SPRING_PROFILES_ACTIVE`: Active profile (dev, prod, test)
- `SERVER_PORT`: Application port (default: 8080)
- `HIBERNATE_DDL_AUTO`: Hibernate DDL mode (update for dev, validate for prod)

## Setup Instructions

### 1. Local Development

1. Copy `.env.example` to `.env`:
```bash
   cp .env.example .env
```

2. Generate a secure JWT secret:
```bash
   openssl rand -base64 64
```

3. Update `.env` with your actual values

4. Never commit `.env` to version control!

### 2. IntelliJ IDEA

1. Install EnvFile plugin
2. Edit Run Configuration
3. Add `.env` file in EnvFile tab

### 3. Production Deployment

Set environment variables in your hosting platform:

**Heroku:**
```bash
heroku config:set JWT_SECRET=your_secret
heroku config:set DB_URL=your_db_url
```

**AWS:**
Use AWS Systems Manager Parameter Store or Secrets Manager

**Docker:**
Use docker-compose.yml or pass via `-e` flag

## Security Best Practices

1. ✅ Never commit secrets to Git
2. ✅ Use different secrets for dev/prod
3. ✅ Rotate JWT secrets periodically
4. ✅ Use strong, random secrets (256+ bits)
5. ✅ Store production secrets in a secret manager