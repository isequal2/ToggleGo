#!/bin/bash

# Script to create a SUPER_ADMIN user
# Usage: ./scripts/create-superadmin.sh <email> <password> <firstName> <lastName>

if [ "$#" -ne 4 ]; then
    echo "Usage: $0 <email> <password> <firstName> <lastName>"
    echo "Example: $0 superadmin@example.com SecurePass123 Super Admin"
    exit 1
fi

EMAIL=$1
PASSWORD=$2
FIRST_NAME=$3
LAST_NAME=$4

echo "Creating SUPER_ADMIN user: $EMAIL"

# Step 1: Login as default admin to get token
echo "Logging in as default admin..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@togglegopayments.com","password":"[password]"}')

TOKEN=$(echo $LOGIN_RESPONSE | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])" 2>/dev/null)

if [ -z "$TOKEN" ]; then
    echo "Error: Failed to login. Make sure the backend is running."
    exit 1
fi

echo "✓ Login successful"

# Step 2: Create new user with SUPER_ADMIN role
echo "Creating user with SUPER_ADMIN role..."
CREATE_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: default-tenant" \
  -d "{
    \"email\": \"$EMAIL\",
    \"firstName\": \"$FIRST_NAME\",
    \"lastName\": \"$LAST_NAME\",
    \"password\": \"$PASSWORD\",
    \"roles\": [\"SUPER_ADMIN\", \"ADMIN\"]
  }")

# Check if user was created successfully
if echo "$CREATE_RESPONSE" | grep -q "created successfully"; then
    echo "✓ User created successfully!"
    echo "$CREATE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$CREATE_RESPONSE"
else
    echo "Error creating user:"
    echo "$CREATE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$CREATE_RESPONSE"
    exit 1
fi

echo ""
echo "SUPER_ADMIN user created:"
echo "  Email: $EMAIL"
echo "  Password: $PASSWORD"
echo "  Roles: SUPER_ADMIN, ADMIN"

