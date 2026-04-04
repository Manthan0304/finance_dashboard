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

