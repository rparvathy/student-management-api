# Student Management API

A REST API for managing students and courses, with many-to-many enrollment between them. Built with Spring Boot, Spring Data JPA and MySQL.

## Tech Stack

- Java 21
- Spring Boot (Spring Web MVC, Spring Data JPA, Bean Validation)
- Hibernate
- MySQL
- Maven
- Lombok

## Features

- CRUD operations for students
- Create and list courses
- Many-to-many relationship between students and courses (join table `student_course`)
- Enroll a student in a course
- Layered architecture: Controller -> Service -> Repository
- DTOs (`StudentRequest`, `StudentResponse`) so entities are never exposed directly
- Input validation with `@Valid`, `@NotBlank` and `@Email`
- Centralised exception handling with `@RestControllerAdvice` (404 for missing students, 400 with field-level messages for invalid input)

## Project Structure

```
src/main/java/com/example/studentapi
|-- controller   REST endpoints
|-- service      business logic and entity <-> DTO mapping
|-- repository   Spring Data JPA repositories
|-- entity       Student and Course entities
|-- dto          request and response classes
|-- exception    custom exception and global handler
```

## Database Design

```
student            course             student_course (join table)
-------            ------             ---------------------------
id (PK)            id (PK)            student_id (FK -> student.id)
name               title              course_id  (FK -> course.id)
email              instructor
```

`Student` is the owning side of the many-to-many relationship (`@JoinTable`), and `Course` is the inverse side (`mappedBy`).

## Getting Started

### Prerequisites

- JDK 21
- MySQL 8 or later
- Maven (or use the included `mvnw` wrapper)

### Setup

1. Clone the repository

   ```
   git clone https://github.com/rparvathy/student-management-api.git
   cd student-management-api
   ```

2. Create the database in MySQL

   ```sql
   CREATE DATABASE studentdb;
   ```

3. Create your configuration file. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` and set your MySQL username and password:

   ```
   spring.datasource.url=jdbc:mysql://localhost:3306/studentdb
   spring.datasource.username=root
   spring.datasource.password=your_password_here
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   ```

4. Run the application

   ```
   ./mvnw spring-boot:run
   ```

   On Windows PowerShell, use `.\mvnw spring-boot:run`.

The API starts on `http://localhost:8080`. Hibernate creates the tables automatically on the first run.

## API Endpoints

### Students

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/students` | Get all students |
| GET | `/students/{id}` | Get a student by id |
| POST | `/students` | Create a student |
| PUT | `/students/{id}` | Update a student |
| DELETE | `/students/{id}` | Delete a student |
| POST | `/students/{studentId}/enroll/{courseId}` | Enroll a student in a course |

### Courses

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/courses` | Get all courses |
| POST | `/courses` | Create a course |

## Sample Requests and Responses

### Create a student

`POST /students`

```json
{
  "name": "Athik",
  "email": "athik123@gmail.com"
}
```

Response:

```json
{
  "id": 1,
  "name": "Athik",
  "email": "athik123@gmail.com",
  "courseTitles": []
}
```

### Create a course

`POST /courses`

```json
{
  "title": "Java Backend",
  "instructor": "Mr. Sharma"
}
```

### Enroll a student in a course

`POST /students/1/enroll/1` (no request body)

Response:

```json
{
  "id": 1,
  "name": "Athik",
  "email": "athik123@gmail.com",
  "courseTitles": ["Java Backend"]
}
```

### Student not found

`GET /students/999` returns `404 Not Found`:

```json
{
  "error": "Student not found with id: 999"
}
```

### Validation error

`POST /students` with an empty name and an invalid email returns `400 Bad Request`:

```json
{
  "name": "Name is required",
  "email": "Email should be valid"
}
```

## Planned Improvements

- Pagination and sorting for list endpoints
- Course DTOs and a not-found exception for courses
- Unit tests for the service layer (JUnit 5 and Mockito)
- Authentication and authorization with Spring Security and JWT
