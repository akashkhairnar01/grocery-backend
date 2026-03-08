# Backend (Spring Boot)

## Requirements

- Java 17
- Maven 3.9+
- MySQL 8.0+

## Database Setup (MySQL)

Create database and user:

```sql
CREATE DATABASE IF NOT EXISTS local_grocery;
CREATE USER IF NOT EXISTS 'grocery_user'@'localhost' IDENTIFIED BY 'grocery_pass';
GRANT ALL PRIVILEGES ON local_grocery.* TO 'grocery_user'@'localhost';
FLUSH PRIVILEGES;
```

Datasource is configured directly in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/local_grocery?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=grocery_user
spring.datasource.password=grocery_pass
```

## Run Backend

```bash
mvn spring-boot:run
```

API URL: `http://localhost:8080`

Tables are auto-created/updated with `spring.jpa.hibernate.ddl-auto=update`.
