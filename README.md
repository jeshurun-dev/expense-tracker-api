# Expense Tracker API

A RESTful Expense Tracker backend built using Java and Spring Boot. The application provides secure user authentication, role-based authorization, and expense management features, including filtering, searching, sorting, pagination, and expense summaries.

## Features

- User registration and authentication using JWT.
- Secure password storage using BCrypt.
- Role-based authorization with USER and ADMIN roles.
- Password change and password reset functionality.
- Email integration for password reset.
- Create, retrieve, update, and delete expenses.
- User-specific expense management.
- Filtering expenses by category, title, amount, and keyword.
- Sorting and pagination.
- Expense summaries and overview statistics.
- Input validation and centralized exception handling.
- Unit testing using JUnit and Mockito.
- API documentation using Swagger / OpenAPI.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.0.6 | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Oracle Database | Primary database |
| H2 Database | Test database |
| JWT (JJWT) | Token-based authentication |
| BCrypt | Password hashing |
| Maven | Build and dependency management |
| JUnit 5 | Unit testing |
| Mockito | Mocking and service-layer testing |
| Swagger / OpenAPI | API documentation |
| JavaMailSender | Email integration |

## Architecture

The application follows a layered architecture:

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic and authorization checks.
- **Repository:** Handles database operations using Spring Data JPA.
- **Entity:** Represents database tables.
- **DTO:** Handles request and response data.
- **Security:** Manages JWT authentication and role-based access.
- **Exception Handling:** Provides centralized exception handling and consistent API responses.

## Authentication and Authorization

The application uses JWT-based authentication.

1. A user registers through the registration endpoint.
2. The user logs in using their registered credentials.
3. The application generates a JWT.
4. The client includes the token in the `Authorization` header for protected endpoints.

```http
Authorization: Bearer <your-jwt-token>
```

### User Roles

| Permission | USER | ADMIN |
|---|---|---|
| Register an account | Yes | Yes |
| Manage own expenses | Yes | Yes |
| View own expenses | Yes | Yes |
| View all users' expenses | No | Yes |
| View all registered users | No | Yes |
| View individual user details | No | Yes |
| Delete own account | Yes | No |
| Delete other users' accounts | No | Yes |
| Modify or delete another user's expenses | No | No |

**Note:** Public registration assigns the USER role by default. The initial ADMIN account must be provisioned separately through a controlled setup process.

## API Endpoints

Base URL:

```text
http://localhost:8080
```

### Authentication – `/auth`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Authenticate user and generate JWT |
| POST | `/auth/forgot-password` | Request password reset |
| POST | `/auth/reset-password` | Reset password using token |

### Users – `/users`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users/add-user` | Register a new user |
| GET | `/users/all-users` | Retrieve all users (ADMIN) |
| GET | `/users/user-details/{id}` | Retrieve user details (ADMIN) |
| PATCH | `/users/change-password` | Change account password |
| DELETE | `/users/delete-user/{id}` | Delete user account according to role permissions |

### Expenses – `/expense`

#### Expense Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/expense/add-expense` | Create an expense |
| GET | `/expense/all-expenses` | Retrieve expenses with pagination |
| GET | `/expense/{id}` | Retrieve expense by ID |
| PUT | `/expense/{id}` | Update expense |
| DELETE | `/expense/{id}` | Delete expense |
| GET | `/expense/my-expenses` | Retrieve authenticated user's expenses |

#### Filtering and Searching

| Method | Endpoint | Description |
|---|---|---|
| GET | `/expense/category/{category}` | Filter by category |
| GET | `/expense/title/{title}` | Filter by title |
| GET | `/expense/category/{category}/title/{title}` | Filter by category and title |
| GET | `/expense/filter` | Filter expenses by category |
| GET | `/expense/search` | Search expenses by keyword |
| GET | `/expense/amount` | Filter by amount |
| GET | `/expense/amountRange` | Filter by amount range |
| GET | `/expense/category/keyword` | Filter by category and keyword |
| GET | `/expense/amount/keyword` | Filter by amount and keyword |

#### Sorting and Pagination

| Method | Endpoint | Description |
|---|---|---|
| GET | `/expense/sorted` | Sort expenses in ascending order |
| GET | `/expense/sortedDesc` | Sort expenses in descending order |
| GET | `/expense/paginated&sorted` | Paginated and ascending sorted results |
| GET | `/expense/paginated&sortedDesc` | Paginated and descending sorted results |
| GET | `/expense/dynamic-sorting` | Dynamic sorting based on direction |

#### Expense Statistics

| Method | Endpoint | Description |
|---|---|---|
| GET | `/expense/totalAmount/category` | Calculate total expenses for a category |
| GET | `/expense/overview` | Retrieve expense overview statistics |
| GET | `/expense/expense-user` | Retrieve expenses grouped or filtered by user |
| GET | `/expense/category-summary` | Retrieve category-based expense summary |

**Note:** Query parameters such as `page`, `size`, `sortBy`, `category`, `keyword`, `amount`, `minAmount`, `maxAmount`, and `direction` are supported by the relevant endpoints.

Regular users can only access their own expense data. ADMIN users can access global expense information, while `/expense/my-expenses` always returns the authenticated user's own expenses.

## Database Configuration

The application uses Oracle Database as its primary database.

Example database URL:

```properties
DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1
```

The application uses environment variables for sensitive configuration.

### Environment Variables

Configure the following variables before running the application:

| Variable | Description |
|---|---|
| `DB_URL` | Oracle database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Secret key used for JWT signing |
| `MAIL_USERNAME` | Gmail account used for sending emails |
| `MAIL_PASSWORD` | Gmail App Password |

Do not commit actual credentials or secrets to version control.

## Running the Application

### Prerequisites

- Java 17 or later
- Maven
- Oracle Database
- Git

### Clone the Repository

```bash
git clone https://github.com/jeshurun-dev/expense-tracker-api.git
cd expense-tracker-api
```

### Configure Environment Variables

Set the required environment variables before starting the application.

### Run the Application

Using Maven Wrapper:

**Windows:**

```bash
mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

Alternatively, run the application from your IDE.

## API Documentation

Once the application is running, access Swagger UI at:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger UI can be used to explore endpoints and test API requests.

For protected endpoints, authenticate using `/auth/login` and provide the returned JWT through the Authorize option.

## Testing

The project includes unit tests using JUnit 5 and Mockito.

H2 is used as an in-memory database for testing, keeping test execution independent of the primary Oracle database.

Run tests using:

**Windows:**

```bash
mvnw.cmd test
```

**Linux / macOS:**

```bash
./mvnw test
```

Latest test results:

- Total tests: 51
- Failures: 0
- Errors: 0
- Skipped: 0

## Project Status

The core backend functionality, authentication, authorization, expense management, password reset, and unit testing are implemented.

This project was developed as a backend engineering portfolio project to demonstrate Java, Spring Boot, REST API development, database integration, security, and unit testing.
