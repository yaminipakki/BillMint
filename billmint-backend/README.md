# BillMint Backend

BillMint is a simple expense-sharing application that your company wants to build so users can track all their shared expenses in one place.

## Run tests
```bash
mvn clean test
```

## Run the app
```bash
mvn spring-boot:run
```

## API Quick Start

### Authentication Required
Most endpoints require JWT authentication. Follow these steps to get started:

### 1. Health Check (Public)
```bash
curl http://localhost:8080/api/health
```

### 2. Register Users (Public)
Register three users and save their JWT tokens:

```bash
# Register User 1
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","password":"password123"}'

# Response includes token:
# {"token":"eyJhbGci...","userId":"...","email":"alice@example.com","name":"Alice"}

# Register User 2
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Bob","email":"bob@example.com","password":"password123"}'

# Register User 3
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Charlie","email":"charlie@example.com","password":"password123"}'
```

**Note:** Save the `userId` and `token` from each response. You'll need them for subsequent requests.

### 3. Login (Public)
If you already have an account, login to get a new token:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"password123"}'
```

### 4. List Users (Protected)
```bash
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 5. Create a Group (Protected)
```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"id":"g1","name":"Trip to Austin"}'
```

### 6. Add Members to Group (Protected)
Replace `USER_ID_1`, `USER_ID_2`, `USER_ID_3` with the actual user IDs from registration:

```bash
curl -X POST http://localhost:8080/api/groups/g1/members \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"userIds":["USER_ID_1","USER_ID_2","USER_ID_3"]}'
```

### 7. Create an Expense (Protected)
```bash
curl -X POST http://localhost:8080/api/groups/g1/expenses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "amount": 120.50,
    "paidByUserId": "USER_ID_1",
    "participantUserIds": ["USER_ID_1","USER_ID_2","USER_ID_3"],
    "description": "Dinner"
  }'
```

### 8. List Expenses (Protected)
```bash
curl http://localhost:8080/api/groups/g1/expenses \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 9. Update an Expense (Protected)
```bash
curl -X PATCH http://localhost:8080/api/groups/g1/expenses/EXPENSE_ID \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "amount": 150.75,
    "description": "Updated dinner",
    "participantUserIds": ["USER_ID_1","USER_ID_2"]
  }'
```

### 10. Delete an Expense (Protected)
```bash
curl -X DELETE http://localhost:8080/api/groups/g1/expenses/EXPENSE_ID \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 11. Get Balances (Protected)
```bash
curl http://localhost:8080/api/groups/g1/balances \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 12. Get Settlement Suggestions (Protected)
```bash
curl http://localhost:8080/api/groups/g1/settlements \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 13. Logout (Protected)
Invalidate your current token:

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```


