# Database Connection Guide

This guide shows you how to connect to the ToggleGo Payments PostgreSQL database from various database clients.

## Connection Details

- **Host**: `localhost` (or `127.0.0.1`)
- **Port**: `5433` (Note: This is mapped from container port 5432)
- **Database**: `togglegopayments`
- **Username**: `togglegouser`
- **Password**: `togglegopass`

## Connection String Format

**JDBC URL** (for Java applications):
```
jdbc:postgresql://localhost:5433/togglegopayments
```

**PostgreSQL Connection String**:
```
postgresql://togglegouser:togglegopass@localhost:5433/togglegopayments
```

**Connection URI**:
```
postgresql://togglegouser:togglegopass@localhost:5433/togglegopayments
```

---

## Method 1: Using Docker (psql - No Installation Required)

If you don't have PostgreSQL client tools installed, you can use Docker to connect:

```bash
# Connect to database using Docker
docker exec -it toggleg-go-postgres psql -U togglegouser -d togglegopayments

# Once connected, you can run SQL queries:
# \dt          - List all tables
# \d table_name - Describe a table
# SELECT * FROM table_name LIMIT 10;
# \q            - Quit
```

**Example queries:**
```sql
-- List all tables
\dt

-- View payment files
SELECT * FROM payment_files LIMIT 10;

-- View bank mappings
SELECT * FROM bank_mappings LIMIT 10;

-- View audit logs
SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 10;
```

---

## Method 2: Install PostgreSQL Client Tools

### macOS (using Homebrew)
```bash
brew install postgresql@15
# Then use:
psql -h localhost -p 5433 -U togglegouser -d togglegopayments
```

### Linux (Ubuntu/Debian)
```bash
sudo apt-get install postgresql-client
psql -h localhost -p 5433 -U togglegouser -d togglegopayments
```

### Windows
Download and install PostgreSQL from: https://www.postgresql.org/download/windows/

---

## Method 3: GUI Database Clients

### pgAdmin (Free, Official PostgreSQL Tool)

1. **Download**: https://www.pgadmin.org/download/
2. **Create New Server**:
   - Right-click "Servers" → "Create" → "Server"
   - **General Tab**:
     - Name: `ToggleGo Payments`
   - **Connection Tab**:
     - Host: `localhost`
     - Port: `5433`
     - Database: `togglegopayments`
     - Username: `togglegouser`
     - Password: `togglegopass`
     - ☑ Save password
   - Click "Save"

### DBeaver (Free, Cross-platform)

1. **Download**: https://dbeaver.io/download/
2. **Create New Connection**:
   - Click "New Database Connection" (plug icon)
   - Select "PostgreSQL"
   - **Connection Settings**:
     - Host: `localhost`
     - Port: `5433`
     - Database: `togglegopayments`
     - Username: `togglegouser`
     - Password: `togglegopass`
   - Click "Test Connection" (download drivers if prompted)
   - Click "Finish"

### TablePlus (macOS/Windows, Free & Paid)

1. **Download**: https://tableplus.com/
2. **Create New Connection**:
   - Click "+" → "New Connection" → "PostgreSQL"
   - **Connection Details**:
     - Name: `ToggleGo Payments`
     - Host: `localhost`
     - Port: `5433`
     - User: `togglegouser`
     - Password: `togglegopass`
     - Database: `togglegopayments`
   - Click "Test" then "Connect"

### DataGrip (JetBrains, Paid)

1. **Download**: https://www.jetbrains.com/datagrip/
2. **Create Data Source**:
   - Click "+" → "Data Source" → "PostgreSQL"
   - **Connection Details**:
     - Host: `localhost`
     - Port: `5433`
     - Database: `togglegopayments`
     - User: `togglegouser`
     - Password: `togglegopass`
   - Click "Test Connection"
   - Click "OK"

### VS Code Extensions

**PostgreSQL Extension**:
1. Install "PostgreSQL" extension by Chris Kolkman
2. Click the PostgreSQL icon in sidebar
3. Click "+" to add connection
4. Enter connection details

**SQLTools Extension**:
1. Install "SQLTools" and "SQLTools PostgreSQL/Cockroach Driver"
2. Click SQLTools icon in sidebar
3. Click "+" → "New Connection"
4. Select "PostgreSQL"
5. Enter connection details

---

## Method 4: Using Python (psycopg2)

```python
import psycopg2

conn = psycopg2.connect(
    host="localhost",
    port=5433,
    database="togglegopayments",
    user="togglegouser",
    password="togglegopass"
)

cursor = conn.cursor()
cursor.execute("SELECT * FROM payment_files LIMIT 10")
rows = cursor.fetchall()
for row in rows:
    print(row)

conn.close()
```

---

## Method 5: Using Node.js (pg)

```javascript
const { Client } = require('pg');

const client = new Client({
  host: 'localhost',
  port: 5433,
  database: 'togglegopayments',
  user: 'togglegouser',
  password: 'togglegopass',
});

client.connect();
client.query('SELECT * FROM payment_files LIMIT 10', (err, res) => {
  console.log(err, res.rows);
  client.end();
});
```

---

## Common Database Tables

Once connected, you can explore these tables:

- `payment_files` - Uploaded payment files
- `bank_mappings` - Bank-specific transformation mappings
- `audit_logs` - Audit trail of all actions
- `tenants` - Multi-tenant organization data
- `users` - User accounts
- `payment_batches` - Payment batch information
- `acknowledgments` - Bank acknowledgment files

**List all tables:**
```sql
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public'
ORDER BY table_name;
```

---

## Troubleshooting

### Connection Refused
- Ensure Docker container is running: `docker ps | grep postgres`
- Check port is correct: `5433` (not 5432)
- Verify container is healthy: `docker ps` should show "(healthy)"

### Authentication Failed
- Double-check username: `togglegouser`
- Double-check password: `togglegopass`
- Verify database name: `togglegopayments`

### Port Already in Use
If port 5433 is already in use, you can:
1. Change the port mapping in `docker-compose.monolith.yml`
2. Or connect to the existing PostgreSQL instance

### View Container Logs
```bash
docker logs toggleg-go-postgres
```

### Restart Database Container
```bash
docker restart toggleg-go-postgres
```

---

## Quick Reference

**Test connection from command line (via Docker):**
```bash
docker exec -it toggleg-go-postgres psql -U togglegouser -d togglegopayments -c "SELECT version();"
```

**View all databases:**
```bash
docker exec -it toggleg-go-postgres psql -U togglegouser -c "\l"
```

**Backup database:**
```bash
docker exec toggleg-go-postgres pg_dump -U togglegouser togglegopayments > backup.sql
```

**Restore database:**
```bash
docker exec -i toggleg-go-postgres psql -U togglegouser togglegopayments < backup.sql
```

