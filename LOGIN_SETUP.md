# Login Setup & Default Admin Account

## Default Admin Account

A default admin account is automatically created when the backend starts:

- **Email**: `admin@togglegopayments.com`
- **Password**: `admin123` (any password works in dev mode)
- **Roles**: `TENANT_ADMIN`, `ADMIN`
- **Status**: `ACTIVE`
- **Tenant**: `default-tenant`

## How to Login

1. Go to: http://localhost:3000/auth/login
2. Enter:
   - Email: `admin@togglegopayments.com`
   - Password: `admin123` (or any password)
3. Click "Sign in"

## User Activation Feature

After logging in as admin:

1. Navigate to: `/admin/users`
2. You'll see a list of all users
3. Click "Activate" or "Deactivate" button next to any user
4. Confirm the action
5. The user's status will be updated immediately

## Features Available to Admin

- ✅ Full access to all features
- ✅ User management (create, edit, activate/deactivate)
- ✅ Tenant management (if SUPER_ADMIN role)
- ✅ Mappings management
- ✅ Files management
- ✅ Billing & usage tracking
- ✅ All CRUD operations

## Troubleshooting

If login fails:
1. Check backend logs: `tail -f /tmp/monolith.log`
2. Verify default admin was created (look for "Default admin initialized")
3. Check database connection
4. Ensure Docker services are running

## API Endpoint

- **POST** `/api/v1/auth/login`
- **Headers**: `X-Tenant-ID: default-tenant`
- **Body**: `{"email": "admin@togglegopayments.com", "password": "admin123"}`

