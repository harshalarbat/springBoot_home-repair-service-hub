# Home Repair Service Hub

A Spring Boot REST API for managing customer profiles and home repair requests. The application uses PostgreSQL to store customer information and repair listings.

## Tech Stack

- Java 21
- Spring Boot 3.5.7
- Spring Data JPA
- PostgreSQL
- Maven
- Hibernate
- Jakarta Validation

## Features

- Create, view, update and partially update customer profiles.
- Create, view, update and partially update repair listings.
- Search customer profiles by area tag.
- Search repair listings by category tag.
- Find repair listings by customer ID.
- Validate incoming request data.
- Handle duplicate customer emails and missing records.
- Store data persistently using PostgreSQL.

## Project Structure

```text
src/main/java/edu/sst/homerepairservicehub/
├── controller/
├── dto/
├── entity/
├── repository/
├── service/
└── HomeRepairServiceHubApplication.java

src/main/resources/
└── application.properties
```

## Prerequisites

Make sure you have installed:

- Java 21 or later
- Maven
- PostgreSQL

## Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE home_repair_service_hub;
```

Configure the database connection in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/home_repair_service_hub
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8080
```

Set your PostgreSQL password as an environment variable before running the application:

```bash
export DB_PASSWORD='your_postgres_password'

## API Endpoints

### Customer Profiles

Base URL: `/api/profiles`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | Get all profiles |
| GET | `/api/profiles/{id}` | Get profile by ID |
| PUT | `/api/profiles/{id}` | Replace a profile |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag={tag}` | Search profiles by tag |

### Repair Listings

Base URL: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a repair listing |
| GET | `/api/listings` | Get all listings |
