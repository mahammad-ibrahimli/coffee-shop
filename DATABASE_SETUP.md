# PostgreSQL Setup (Local)

## Prerequisites
- PostgreSQL installed locally (download from https://www.postgresql.org/download/)
- PostgreSQL service running on port 5432

## Database Setup

### 1. Create Database
```sql
CREATE DATABASE coffee_shop;
```

### 2. Create User (Optional)
```sql
CREATE USER coffee_user WITH PASSWORD 'coffee_password';
GRANT ALL PRIVILEGES ON DATABASE coffee_shop TO coffee_user;
```

### 3. Update Database Configuration
If you use different credentials, update `config/DatabaseConfig.java`:
```java
private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/coffee_shop";
private static final String USERNAME = "your_username";
private static final String PASSWORD = "your_password";
```

### 4. Run Schema Initialization
The application will automatically initialize the database schema on first run using `src/main/resources/sql/schema.sql`.

Alternatively, run manually:
```bash
psql -U postgres -d coffee_shop -f src/main/resources/sql/schema.sql
```

## Database Schema
- `products` table: Stores coffee product information
- `favorites` table: Stores user favorite product IDs

## Connection Details
- Host: localhost
- Port: 5432
- Database: coffee_shop
- Username: postgres
- Password: postgres (default - change this in production)
