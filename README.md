# OTP Authentication Backend

Simple backend for password-less authentication using email OTP with admin management.

## Tech Stack

- Java 17 + Spring Boot 3.2
- Firebase Firestore (Database)
- Gmail SMTP (Email)
- JWT (Authentication)

## Features

- Email OTP authentication
- Role-based access (Super Admin, Admin, Jr Admin)
- Admin approval workflow
- JWT token security

## Quick Start

1. **Clone repo**
```bash
git clone https://github.com/mayurvare/otp-authentication-backend.git
cd otp-authentication-backend
```

2. **Configure Gmail**
   - Get App Password from Google Account → Security → App Passwords
   - Update `src/main/resources/application.properties`:
   ```properties
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-16-char-password
   ```

3. **Configure Firebase**
   - Create Firebase project with Firestore
   - Download service account JSON
   - Save as `src/main/resources/firebase-service-account.json`

4. **Run**
```bash
mvn spring-boot:run
```

App runs on `http://localhost:8080`

## How It Works

1. User registers → Status: PENDING
2. Super Admin approves with role
3. User logs in with OTP
4. Gets JWT token
5. Access protected APIs

## API Endpoints

**Auth:**
- `POST /api/auth/register` - Register
- `POST /api/auth/send-otp` - Send OTP
- `POST /api/auth/verify-otp` - Login

**User:**
- `GET /api/user/profile` - Get profile

**Super Admin:**
- `GET /api/super-admin/pending-users` - View pending
- `POST /api/super-admin/approve-user` - Approve
- `POST /api/super-admin/reject-user` - Reject
- `GET /api/super-admin/all-users` - View all

## Testing

1. Import `postman_collection.json` in Postman
2. Login as Super Admin (auto-created on startup)
3. Test complete flow

See `TESTING_GUIDE.md` for details.

## Roles

- **SUPER_ADMIN** - Full access
- **ADMIN** - Standard access
- **JR_ADMIN** - Limited access
- **PENDING** - Awaiting approval

## Author

Mayur Vare  
mayurvare404@gmail.com  
[@mayurvare](https://github.com/mayurvare)

## License

MIT
