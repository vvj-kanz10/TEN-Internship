# D3T1 - JPA Hibernate SQL Connect

Spring Boot app that connects to MySQL through JPA/Hibernate. It has a `Student` entity, a repository with custom JPQL queries, a small REST API, input checks and automated tests.

## What's inside

| Part | File | What it does |
|---|---|---|
| Entity | `entity/Student.java` | Maps to the `students` table. Validation annotations are the input checks. |
| Repository | `repository/StudentRepository.java` | Extends `JpaRepository` and adds custom JPQL queries. |
| Controller | `controller/StudentController.java` | REST endpoints that use the repository. |
| Tests | `src/test/...` | Repository tests and API tests (run on in-memory H2, no MySQL needed). |

## Custom JPQL queries

- `findByDepartmentIgnoreCaseSorted` - students in a department, sorted by name
- `findTopStudents` - students with CGPA at or above a value, highest first
- `searchByName` - partial, case-insensitive name search
- `averageCgpaByDepartment` - average CGPA for a department

## Setup

1. Install Java 17+ and MySQL.
2. Open `src/main/resources/application.properties` and set your MySQL username and password.
   The database `day3_db` is created automatically.
3. Run:
   ```
   mvn spring-boot:run
   ```

## Run the tests

```
mvn test
```

## API

| Method | URL | Description |
|---|---|---|
| POST | `/students` | Create a student |
| GET | `/students` | List all |
| GET | `/students/{id}` | Get one (404 if missing) |
| GET | `/students/department/{dept}` | Students in a department |
| GET | `/students/department/{dept}/average-cgpa` | Average CGPA |
| GET | `/students/top?minCgpa=9.0` | Top students |
| GET | `/students/search?name=anu` | Search by name |

Example:
```
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"name":"Anu Menon","email":"anu@example.com","department":"CSE","cgpa":9.5}'
```

## Input checks

- `name`, `email`, `department` cannot be blank
- `email` must be a valid email and unique (duplicate gives 409)
- `cgpa` must be between 0 and 10
- Query params (`minCgpa`, `name`) are validated too
- Bad input returns 400
