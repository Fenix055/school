package ru.hogwarts.school.controller;

import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.StudentRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@RestController
@RequestMapping("student")
public class StudentController {
    private final StudentService studentService;
    private final StudentRepository studentRepository;

    public StudentController(StudentService studentService, StudentRepository studentRepository) {
        this.studentService = studentService;
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.createStudent(student);
    }

    @GetMapping("{id}")
    public ResponseEntity<Student> getStudentInfo(@PathVariable Long id) {
        Student student = studentService.findStudent(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    @PutMapping
    public ResponseEntity<Student> editStudent(@RequestBody Student student) {
        Student foundStudent = studentService.editStudent(student);
        if (foundStudent == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        return ResponseEntity.ok(foundStudent);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        Student deleted = studentService.deleteStudent(id);
        if (deleted == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("filter")
    public List<Student> filterByAge(@RequestParam int age) {
        return studentService.filterByAge(age);
    }

    @GetMapping("age-between")
    public List<Student> findByAgeBetween(@RequestParam int min, @RequestParam int max) {
        return studentService.findByAgeBetween(min, max);
    }

    @GetMapping("{id}/faculty")
    public ResponseEntity<Faculty> getFacultyByStudent(@PathVariable Long id) {
        Faculty faculty = studentService.getFacultyByStudentId(id);
        if (faculty == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(faculty);
    }

    @GetMapping("count")
    public Long getCountOfAllStudents() {
        return studentService.getCountOfAllStudents();
    }

    @GetMapping("average-age")
    public Double getAverageAgeOfStudents() {
        return studentService.getAverageAgeOfStudents();
    }

    @GetMapping("last-five")
    public List<Student> getLastFiveStudents() {
        return studentService.getLastFiveStudents();
    }

    @GetMapping("names-with-a")
    public List<String> getAllNamesStartingWithA() {
        return studentService.getAllNamesStartingWithA();
    }

    @GetMapping("average-age-stream")
    public Double getAverageAgeUsingStreams() {
        return studentService.getAverageAgeStreams();
    }

    @GetMapping("students/print-parallel")
    public void printParallel() {
        List<Student> students = studentRepository.findAll();
        if (students.size() < 6) {
            System.out.println("Ошибка: Для теста многопоточности в базе должно быть минимум 6 студентов!");
            return;
        }

        System.out.println(students.get(0).getName());
        System.out.println(students.get(1).getName());

        Thread thread1 = new Thread(() -> {
            System.out.println(students.get(2).getName());
            System.out.println(students.get(3).getName());
        });

        Thread thread2 = new Thread(() -> {
            System.out.println(students.get(4).getName());
            System.out.println(students.get(5).getName());
        });

        thread1.start();
        thread2.start();
    }

    private synchronized void printNameSynchronized(String name) { System.out.println(name); }

    @GetMapping("students/print-synchronized")
    public void printSynchronized() {
        List<Student> students = studentRepository.findAll();
        if (students.size() < 6) {
            System.out.println("Ошибка: Для теста синхронизации в базе должно быть минимум 6 студентов!");
            return;
        }

        printNameSynchronized(students.get(0).getName());
        printNameSynchronized(students.get(1).getName());

        Thread thread1 = new Thread(() -> {
            printNameSynchronized(students.get(2).getName());
            printNameSynchronized(students.get(3).getName());
        });

        Thread thread2 = new Thread(() -> {
            printNameSynchronized(students.get(4).getName());
            printNameSynchronized(students.get(5).getName());
        });

        thread1.start();
        thread2.start();
    }

}