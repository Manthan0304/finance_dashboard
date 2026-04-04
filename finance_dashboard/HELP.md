# Getting Started

### Quick Start with Docker

The easiest way to run the app is with Docker and docker-compose. No manual database setup required.

**Prerequisites:**
- Docker and docker-compose installed

**Steps:**

1. Copy the example env file:
   ```bash
   copy .env.example .env
   ```

2. (Optional) Update `.env` with your local credentials.

3. Start the full stack (app + PostgreSQL):
   ```bash
   docker-compose up
   ```

4. Wait for both services to be healthy, then access the app at `http://localhost:8080/api/docs/swagger-ui.html`

5. Stop everything:
   ```bash
   docker-compose down
   ```

**Docker troubleshooting:**

- If the app fails to connect to the database, check the db service is healthy:
  ```bash
  docker-compose ps
  ```

- View app logs:
  ```bash
  docker-compose logs app
  ```

- View database logs:
  ```bash
  docker-compose logs db
  ```

- Clean up everything and start fresh:
  ```bash
  docker-compose down -v
  docker-compose up --build
  ```

---

### Local development (without Docker)

This app reads sensitive and machine-specific values from environment variables. Keep real secrets in your shell, IDE run configuration, or an untracked `.env` file copied from the example.

Safe placeholder defaults exist for local development, but you should override them for any real environment.

Recommended overrides:

- `SPRING_DATASOURCE_PASSWORD`
- `APP_JWT_SECRET`

Optional overrides:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `APP_CORS_ALLOWED_ORIGINS`
- `SERVER_PORT`

### Using a local `.env` file (non-Docker)

- `.env` is already ignored by Git in this repo.
- Copy `.env.example` to `.env`.
- Fill in your local values.
- The app automatically loads `.env` from the project root at startup.

### Reference Documentation

For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.0.5/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.0.5/maven-plugin/build-image.html)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the
parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

## 🌱 Database Seeding (Initial Admin User)

After the application starts, you may want to create an initial admin user to access the system. You have two options:

### Option 1: Using psql (PostgreSQL Command Line)

Connect to the database directly:

```bash
# Connect to PostgreSQL
psql -U postgres -d finance_dashboard
```

Then insert the admin user:

```sql
INSERT INTO users 
  (id, name, email, password, role, status, is_deleted, created_at, updated_at)
VALUES (
  '550e8400-e29b-41d4-a716-446655440000',
  'Admin User',
  'admin@example.com',
  '$2a$10$slYQmyNdGzin7olVyhuBa.TtxMH6IqUtiHW0ResPlzm08fc7z6jsm',
  'ADMIN',
  'ACTIVE',
  false,
  NOW(),
  NOW()
);
```

**Credentials:**
- Email: `admin@example.com`
- Password: `password123`

### Option 2: Using Docker

If running with Docker, execute the SQL from outside the container:

```bash
# Connect to database in Docker
docker-compose exec db psql -U postgres -d finance_dashboard
```

Then paste the INSERT statement above.

### Option 3: Using the API

Once you have any user account, you can use the API to create more users:

```bash
# 1. Login with admin credentials
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "password123"
  }'

# 2. Copy the accessToken from response

# 3. Create a new user
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "newuser@example.com",
    "name": "New User",
    "password": "SecurePass123!",
    "role": "ANALYST"
  }'
```

### Verify User Creation

To verify the admin user was created successfully:

```sql
SELECT * FROM users WHERE email = 'admin@example.com';
```

**Expected output:**
```
id                    | Admin User | admin@example.com | [bcrypt hash] | ADMIN | ACTIVE | false | [timestamp] | [timestamp]
```
