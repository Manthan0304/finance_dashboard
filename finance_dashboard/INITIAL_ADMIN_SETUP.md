📝 INITIAL ADMIN USER SETUP
═══════════════════════════════════════════════════════════════════════════════

After running the application, create an initial admin user to access the system.

┌─────────────────────────────────────────────────────────────────────────────┐
│ OPTION 1: Using psql (PostgreSQL Command Line)                             │
└─────────────────────────────────────────────────────────────────────────────┘

Step 1: Connect to PostgreSQL
────────────────────────────────
```bash
psql -U postgres -d finance_dashboard
```

Step 2: Insert Admin User
──────────────────────────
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

Step 3: Verify Creation
────────────────────────
```sql
SELECT * FROM users WHERE email = 'admin@example.com';
```

Step 4: Exit psql
──────────────────
```
\q
```

Credentials:
  📧 Email: admin@example.com
  🔐 Password: password123

┌─────────────────────────────────────────────────────────────────────────────┐
│ OPTION 2: Using Docker                                                     │
└─────────────────────────────────────────────────────────────────────────────┘

Step 1: Connect to Database in Docker
──────────────────────────────────────
```bash
docker-compose exec db psql -U postgres -d finance_dashboard
```

Step 2: Copy and paste the SQL from Option 1 above

Step 3: Exit with \q

┌─────────────────────────────────────────────────────────────────────────────┐
│ OPTION 3: Using the API (After Admin User Exists)                         │
└─────────────────────────────────────────────────────────────────────────────┘

Step 1: Login with Admin Credentials
─────────────────────────────────────
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "password123"
  }'
```

Sample Response:
```json
{
  "status": "success",
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "email": "admin@example.com",
      "name": "Admin User",
      "role": "ADMIN",
      "status": "ACTIVE"
    }
  }
}
```

Step 2: Copy the accessToken

Step 3: Create New User
─────────────────────────
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Authorization: Bearer <YOUR_ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "analyst@example.com",
    "name": "Analyst User",
    "password": "SecurePass123!",
    "role": "ANALYST"
  }'
```

═══════════════════════════════════════════════════════════════════════════════

🔐 DEFAULT ADMIN CREDENTIALS
────────────────────────────────

Email:    admin@example.com
Password: password123

⚠️ IMPORTANT SECURITY NOTES:
───────────────────────────

✓ This is a DEFAULT password for LOCAL DEVELOPMENT ONLY
✓ CHANGE THIS PASSWORD in production immediately
✓ The password is already BCrypt-hashed in the database
✓ Never commit this to version control in production

Password Hash Breakdown:
  Algorithm: BCrypt
  Cost: 10 ($2a$10$)
  Salt & Hash: slYQmyNdGzin7olVyhuBa.TtxMH6IqUtiHW0ResPlzm08fc7z6jsm

═══════════════════════════════════════════════════════════════════════════════

✅ VERIFICATION STEPS
──────────────────────

1. Connect to psql:
   ```bash
   psql -U postgres -d finance_dashboard
   ```

2. Query the users table:
   ```sql
   SELECT id, email, name, role, status FROM users;
   ```

3. Expected output should include the admin user:
   ```
   id    | email              | name       | role  | status
   ------+--------------------+------------+-------+--------
   1     | admin@example.com   | Admin User | ADMIN | ACTIVE
   ```

4. Test login via API:
   - Use the credentials above
   - You should receive a valid JWT token

═══════════════════════════════════════════════════════════════════════════════

🚀 NEXT STEPS
─────────────

1. ✅ Create initial admin user (see above)
2. 📧 Login with: admin@example.com / password123
3. 🎫 Get JWT token from login response
4. 👥 Create more users using the API
5. 📊 Start using the application

═══════════════════════════════════════════════════════════════════════════════

📚 REFERENCES
─────────────

- See HELP.md for full setup instructions
- See README.md for complete API documentation
- See requests/auth/login.json for login endpoint details
- See requests/users/create.json for user creation endpoint

═══════════════════════════════════════════════════════════════════════════════

Last Updated: April 5, 2026
Version: 1.0.0

