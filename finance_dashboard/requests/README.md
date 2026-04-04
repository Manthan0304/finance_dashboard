# API Requests Documentation

This folder contains detailed examples of all API endpoints with request/response formats, validation rules, and error scenarios.

## 📋 Folder Structure

```
requests/
├── auth/
│   └── login.json                    # Authentication endpoint
├── users/
│   ├── create.json                   # Create new user (ADMIN)
│   ├── list.json                     # List all users (ADMIN)
│   ├── get.json                      # Get user by ID (ADMIN)
│   ├── update.json                   # Update user (ADMIN)
│   ├── update_status.json            # Change user status (ADMIN)
│   └── delete.json                   # Delete user (ADMIN)
├── records/
│   ├── create.json                   # Create financial record
│   ├── list.json                     # List financial records
│   ├── get.json                      # Get record by ID
│   ├── update.json                   # Update financial record
│   └── delete.json                   # Delete financial record
├── dashboard/
│   ├── summary.json                  # Get financial summary
│   └── recent_activity.json          # Get recent transactions
└── README.md                         # This file
```

## 🔐 Authentication

All endpoints except `/auth/login` require a valid JWT token in the `Authorization` header:

```
Authorization: Bearer <JWT_TOKEN>
```

To get a token:
1. Call `POST /auth/login` with email and password
2. Extract `accessToken` from response
3. Use this token for all subsequent requests

## 📡 Base URL

```
Local:  http://localhost:8080/api
Docker: http://localhost:8080/api
```

## 🔑 Available Endpoints

### Authentication
- **POST** `/auth/login` - Login with email and password

### User Management (ADMIN only)
- **POST** `/users` - Create new user
- **GET** `/users` - List all users
- **GET** `/users/{id}` - Get user by ID
- **PUT** `/users/{id}` - Update user
- **PATCH** `/users/{id}/status` - Update user status
- **DELETE** `/users/{id}` - Delete user

### Financial Records
- **POST** `/records` - Create financial record
- **GET** `/records` - List financial records (with filters)
- **GET** `/records/{id}` - Get record by ID
- **PUT** `/records/{id}` - Update financial record
- **DELETE** `/records/{id}` - Delete financial record

### Dashboard Analytics
- **GET** `/dashboard/summary` - Get financial summary
- **GET** `/dashboard/recent-activity` - Get recent transactions

## 🔍 How to Use This Documentation

Each endpoint file contains:
- ✅ **Endpoint details** (method, URL, description)
- ✅ **Request format** (headers, body, parameters)
- ✅ **Validation rules** (required fields, formats, constraints)
- ✅ **Success response** (status code, response body)
- ✅ **Error responses** (various error scenarios)
- ✅ **Important notes** (permissions, special behavior)

### Example Usage

1. Open the relevant endpoint file (e.g., `auth/login.json`)
2. Copy the request body
3. Send using your API client (Postman, cURL, etc.)
4. Compare your response with the examples provided

## 🧪 Testing with Tools

### Using cURL

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"YourPassword123!"}'

# List records (with token)
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### Using Postman

1. Import the JSON files as request templates
2. Set up environment variables for:
   - `base_url` = `http://localhost:8080/api`
   - `jwt_token` = (copy from login response)
3. Use `{{base_url}}/path` in request URLs
4. Use `Authorization: Bearer {{jwt_token}}` in headers

### Using Swagger UI

Access interactive API documentation at:
```
http://localhost:8080/api/docs/swagger-ui.html
```

- Try out endpoints directly
- See live request/response formats
- Authorize with JWT token in the UI

## ⚠️ Important Notes

### Authorization
- **ADMIN** endpoints: Only accessible by users with ADMIN role
- **Authenticated** endpoints: Accessible by any authenticated user
- **Public** endpoints: No authentication required

### Rate Limiting
- Rate limiting is applied to prevent abuse
- Returns `429 Too Many Requests` if limit exceeded

### Soft Deletes
- DELETE endpoints perform soft deletes (mark as deleted)
- Deleted records are hidden from normal queries
- Cannot be restored via API

### Timestamps
- All timestamps are in ISO 8601 format (UTC)
- Date parameters use YYYY-MM-DD format
- Cannot set future dates for records

## 📞 API Documentation

For more comprehensive documentation, see:
- **Main README**: `README.md` - Full project overview
- **Docker Guide**: `DOCKER_COMMANDS.md` - Docker command reference
- **Getting Started**: `HELP.md` - Setup and troubleshooting
- **Swagger UI**: `http://localhost:8080/api/docs/swagger-ui.html` - Interactive docs

## 🐛 Common Issues

### 401 Unauthorized
- JWT token is missing, invalid, or expired
- Make sure token is included in `Authorization: Bearer <token>`

### 403 Forbidden
- User doesn't have required role (e.g., ADMIN)
- Use a user with appropriate role

### 404 Not Found
- Resource with given ID doesn't exist
- Or resource has been soft-deleted

### 409 Conflict
- Email already exists (for user creation)
- Try with a different email

### 400 Bad Request
- Validation error (missing or invalid fields)
- Check field formats and constraints

---

**Last Updated:** April 5, 2026  
**Version:** 1.0.0

