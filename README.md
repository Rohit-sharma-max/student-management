# student-management

My Spring Boot lab project for UCS067. I started with a basic list of students in memory and kept adding features in each lab until it had a MySQL database, courses, input checks, tests, and basic login.

Built using Java 21, Spring Boot 4.1.1, and MySQL (`studentdb`), running on port `8081`.

## What I Built and Learned

### Experiment 3 - Working with an ArrayList
At first there was no database, so I kept all student records inside an `ArrayList` in `HelloController` and made endpoints to view, add, edit, and remove students.
I learned how `@RestController`, `@RequestBody`, and `@PathVariable` work, and why `Student` needs an empty constructor plus getters and setters for JSON. I also saw that all added students vanish when the server stops.

### Experiment 4 - Connecting MySQL and JPA
Added JPA and the MySQL driver in `pom.xml`, created the `studentdb` database, and added the connection settings in `application.properties`. Turned `Student` into an `@Entity` and added `StudentRepository`.
Here I learned that `JpaRepository` already gives `findAll()`, `findById()`, `save()`, and `deleteById()` without writing database queries by hand, and Hibernate creates the table on its own. Best part was seeing the saved data still there after restarting IntelliJ.

### Experiment 5 - Search, Pagination and Sorting
Added `findByName`, `findByNameContaining`, and `findByEmail` in `StudentRepository`, plus `/students/page` and `/students/sort/name`.
I learned that Spring Data JPA reads the method name itself and builds the search query automatically (like partial name matching for `Containing`). Also learned how `Pageable` and `Sort` split big lists into pages instead of returning everything in one go.

### Experiment 6 - Student and Course Relationship
Created `Course.java` and `CourseRepository.java`, then linked `Student` (`@OneToMany`) and `Course` (`@ManyToOne`) so each student can enroll in multiple courses.
Learned that `Course` stores the student reference column in the table. When I first ran it, JSON went into an infinite loop between student and course, and I learned to stop that loop using `@JsonManagedReference` and `@JsonBackReference`.

### Experiment 7 - Input Validation and Error Handling
Added the validation starter, put `@NotBlank` and `@Email` on `Student`, added `@Valid` in `HelloController`, and made `GlobalExceptionHandler` with `@RestControllerAdvice`.
Learned why you have to check user input before saving it, and how `@ExceptionHandler(MethodArgumentNotValidException.class)` catches bad requests in one place and sends back readable `400` messages instead of a huge error page.

### Experiment 8 - Auto IDs and Automated Tests
Updated `Student.id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)` and switched the database column to auto increment (had to temporarily unlink and re-link the foreign key on `course` in MySQL). Tested the routes and wrote automated tests in `StudentManagementApplicationTests.java` using `MockMvc`.
Learned not to send an `id` when creating a new student if the database generates it, and how `MockMvc` checks response codes (`200`, `201`, `400`, `404`) automatically.

### Experiment 9 - Basic Login with Spring Security
Added `spring-boot-starter-security`, set the demo login details in `application.properties`, and created `SecurityConfig.java`.
Right after adding security, every route got locked with a random startup key in the console. Learned how `SecurityFilterChain` lets `GET /hello` stay open (`permitAll()`) while keeping `/students` and `/courses` protected with HTTP Basic auth (`401` when login is missing or wrong).

## Main Routes

- `/hello` - public welcome message
- `/students` and `/students/{id}` - list, view, add, update, or remove students
- `/students/search/name/{name}`, `/contains/{keyword}`, `/email/{email}` - search students
- `/students/page` and `/students/sort/name` - paging and sorting
- `/courses` and `/students/{studentId}/courses` - list courses or assign a course to a student

## How to Run

1. Make sure MySQL is running with a database named `studentdb` and check the database settings in `src/main/resources/application.properties`.
2. Start `StudentManagementApplication` from IntelliJ, or run `mvnw.cmd spring-boot:run` in the terminal.
3. Run the automated tests with `mvnw.cmd test`.
4. Protected routes use the demo HTTP Basic login configured inside `application.properties`.
