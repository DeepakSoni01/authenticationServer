package com.example.authenticationServer.Entity;

public class extra {
    // ===== Database Setup Script (MySQL) =====
/*
i want to create an authentication. server that. has two functionality login and signup,
 the user should be able to create a New account and login using those credential .
 user should get access token and refresh token as response that access token should be.
  used to call apis of different api of different microservices in my application .
  the token should be role base as user or admin write enterprise grid code of an
  enterprise grid solutions in java springboot .
 also explain in detail how the solution works . you. can use mysql as a database
-- Create database
CREATE DATABASE IF NOT EXISTS enterprise_auth_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Use the database
USE enterprise_auth_db;

-- Grant privileges (replace 'your_username' and 'your_password')
GRANT ALL PRIVILEGES ON enterprise_auth_db.* TO 'your_username'@'localhost';
FLUSH PRIVILEGES;

-- Tables will be created automatically by Hibernate
*/

// ===== API Usage Examples =====
/*

# 1. User Registration
POST http://localhost:8080/api/auth/signup
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "password": "SecurePass123!",
    "role": "USER"
}

# 2. User Login
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
    "email": "john.doe@example.com",
    "password": "SecurePass123!"
}

# 3. Refresh Token
POST http://localhost:8080/api/auth/refresh
Content-Type: application/json

{
    "refreshToken": "your-refresh-token-here"
}

# 4. Get Current User Profile
GET http://localhost:8080/api/auth/me
Authorization: Bearer your-access-token-here

# 5. Verify Token (for microservices)
POST http://localhost:8080/api/auth/verify
Content-Type: application/json

{
    "token": "your-access-token-here"
}

# 6. Admin: Get All Users
GET http://localhost:8080/api/admin/users?page=0&size=10
Authorization: Bearer admin-access-token-here

# 7. Logout
POST http://localhost:8080/api/auth/logout
Content-Type: application/json
Authorization: Bearer your-access-token-here

{
    "refreshToken": "your-refresh-token-here"
}

# 8. Health Check
GET http://localhost:8080/api/health

*/
}

