# Docker Quick Reference

## Basic Commands

### Start the application
```bash
docker-compose up
```

### Start in background (detached mode)
```bash
docker-compose up -d
```

### Stop the application
```bash
docker-compose down
```

### Stop and remove all data (clean slate)
```bash
docker-compose down -v
```

### Rebuild images after code changes
```bash
docker-compose up --build
```

## Viewing Logs

### View all logs
```bash
docker-compose logs
```

### View app logs only
```bash
docker-compose logs app
```

### View database logs only
```bash
docker-compose logs db
```

### Follow logs in real-time
```bash
docker-compose logs -f
```

## Checking Status

### View running containers and their status
```bash
docker-compose ps
```

### Check if database is ready
```bash
docker-compose exec db pg_isready -U postgres
```

## Environment Variables

All environment variables from `.env` are automatically loaded by docker-compose.

Key variables for Docker:
- `SPRING_DATASOURCE_USERNAME` - Database user (default: postgres)
- `SPRING_DATASOURCE_PASSWORD` - Database password (default: postgres)
- `APP_JWT_SECRET` - JWT secret key (must be long for HS512)
- `APP_CORS_ALLOWED_ORIGINS` - Allowed CORS origins

## Accessing the Application

- **Swagger UI**: http://localhost:8080/api/docs/swagger-ui.html
- **API Base URL**: http://localhost:8080/api
- **Database**: localhost:5432 (from host machine)

## Troubleshooting

### App can't connect to database
1. Check if db service is healthy:
   ```bash
   docker-compose ps
   ```
2. Check database logs:
   ```bash
   docker-compose logs db
   ```
3. Wait for db to be ready (usually 10-15 seconds after starting)

### Port already in use
If port 8080 or 5432 is already in use, edit `docker-compose.yml` and change the host port mapping:
```yaml
ports:
  - "9080:8080"  # Maps host port 9080 to container port 8080
```

### Build fails
Clear Docker cache and rebuild:
```bash
docker-compose down
docker system prune
docker-compose up --build
```

### Database data persists between restarts
This is intentional—the `postgres_data` volume persists. To start fresh, use:
```bash
docker-compose down -v
docker-compose up
```

