//package com.example.ucs067.studentmanagement.controller;
//import com.example.ucs067.studentmanagement.Student;
//import com.example.ucs067.studentmanagement.repository.StudentRepo;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@RestController
//public class HelloController {
//
//
//    private final List<Student> studentDb = new ArrayList<>();
//
//    public HelloController() {
//        studentDb.add(new Student(1L, "Rahul", "rahul@example.com"));
//        studentDb.add(new Student(2L, "Priya", "priya@example.com"));
//        studentDb.add(new Student(3L, "Amit", "amit@example.com"));
//    }
//
//    @PostMapping("st")
//    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
//        studentDb.add(student);
//        return  ResponseEntity.ok(student);
//    }
//
//
//
//    @GetMapping("/studentsList")
//    public ResponseEntity<List<Student>> getStudentById() {
//        return ResponseEntity.ok(studentDb);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<Student> updateStudent(@PathVariable int id, @RequestBody Student updatedStudent) {
//        Student student = findById(id);
//        if (student != null) {
//            student.setName(updatedStudent.getName());
//            student.setEmail(updatedStudent.getEmail());
//            return ResponseEntity.ok(student);
//        }
//        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteStudent(@PathVariable int id) {
//        boolean removed = studentDb.removeIf(student -> student.getId() == id);
//        if (removed) {
//            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//        }
//        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
//    }
//
//    private Student findById(int id) {
//        for (Student s : studentDb) {
//            if (s.getId() == id) {
//                return s;
//            }
//        }
//        return null;
//    }
//}


package com.example.ucs067.studentmanagement.controller;

import com.example.ucs067.studentmanagement.Student;
import com.example.ucs067.studentmanagement.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.ucs067.studentmanagement.repository.CourseRepository;
import com.example.ucs067.studentmanagement.Course;

import java.util.List;

@RestController
public class HelloController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public HelloController(
            StudentRepository studentRepository,
            CourseRepository courseRepository) {

        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, Spring Boot!";
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        if (studentRepository.existsById(id)) {
            return ResponseEntity.ok(studentRepository.findById(id).get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student saved = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student updatedStudent) {
        if (studentRepository.existsById(id)) {
            Student student = studentRepository.findById(id).get();
            student.setName(updatedStudent.getName());
            student.setEmail(updatedStudent.getEmail());
            Student saved = studentRepository.save(student);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return ResponseEntity.ok("Student deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/students/search/name/{name}")
    public List<Student> searchByName(@PathVariable String name) {
        return studentRepository.findByName(name);
    }

    @GetMapping("/students/search/name/contains/{keyword}")
    public List<Student> searchByNameContaining(@PathVariable String keyword) {
        return studentRepository.findByNameContaining(keyword);
    }

    @GetMapping("/students/search/email/{email}")
    public List<Student> searchByEmail(@PathVariable String email) {
        return studentRepository.findByEmail(email);
    }

    @GetMapping("/students/page")
    public Page<Student> getStudentsPage(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    @GetMapping("/students/sort/name")
    public List<Student> getStudentsSortedByName() {
        return studentRepository.findAll(Sort.by("name"));
    }

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    @PostMapping("/students/{studentId}/courses")
    public ResponseEntity<Course> addCourseToStudent(
            @PathVariable int studentId,
            @RequestBody Course course) {

        return studentRepository.findById((long) studentId)
                .map(student -> {
                    course.setStudent(student);
                    Course savedCourse = courseRepository.save(course);
                    return ResponseEntity.ok(savedCourse);
                })
                .orElse(ResponseEntity.notFound().build());
    }

}