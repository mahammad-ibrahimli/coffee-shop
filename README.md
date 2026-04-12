# Coffee Shop Backend

A Java-based backend application for a coffee shop with PostgreSQL database integration.

**Note:** This project is written only for the purpose of learning Java Core.

## Features

- **Product Management**: CRUD operations for coffee products
- **Favorites System**: User favorite product management
- **Security**: Rate limiting and request validation
- **Database**: PostgreSQL with connection pooling (HikariCP)
- **Templating**: Thymeleaf for server-side rendering

## Tech Stack

- **Java 11**
- **Maven** (build tool)
- **PostgreSQL** (database)
- **Thymeleaf** (templating engine)
- **Gson** (JSON parsing)
- **SLF4J** (logging)
- **HikariCP** (connection pooling)

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- PostgreSQL (running on port 5432)

## Database Setup

See [DATABASE_SETUP.md](DATABASE_SETUP.md) for detailed instructions.

### Quick Setup

```sql
CREATE DATABASE coffee_shop;
```

The application will automatically initialize the schema on first run.

## Installation

```bash
# Clone the repository
git clone <repository-url>
cd coffe-shop

# Build the project
mvn clean package
```

## Running the Application

```bash
# Using Maven exec plugin
mvn exec:java

# Or run the JAR directly
java -jar target/coffee-backend-1.0-SNAPSHOT.jar
```

## Project Structure

```text
src/
├── main/
│   ├── java/
│   │   ├── CoffeeServer.java          # Main application entry point
│   │   ├── config/                    # Configuration classes
│   │   │   ├── DatabaseConfig.java
│   │   │   ├── DatabaseInitializer.java
│   │   │   └── ThymeleafConfig.java
│   │   ├── model/                     # Data models
│   │   │   ├── Product.java
│   │   │   └── Favorite.java
│   │   ├── repository/                # Data access layer
│   │   │   ├── ProductRepository.java
│   │   │   └── FavoriteRepository.java
│   │   ├── service/                   # Business logic
│   │   │   ├── ProductService.java
│   │   │   └── FavoriteService.java
│   │   ├── security/                  # Security components
│   │   │   ├── filter/
│   │   │   └── validation/
│   │   └── exceptions/                # Custom exceptions
│   └── resources/
│       └── sql/
│           └── schema.sql             # Database schema
```

## Database Schema

- **products**: Stores coffee product information
- **favorites**: Stores user favorite product IDs

## Configuration

Database connection settings can be configured in `config/DatabaseConfig.java`:

```java
private static final String JDBC_URL = "jdbc:postgresql://localhost:5432/coffee_shop";
private static final String USERNAME = "postgres";
private static final String PASSWORD = "postgres";
```

## Development

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package
mvn package
```

## License

This project is licensed under the MIT License.
