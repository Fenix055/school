package ru.hogwarts.school.controller;

import ru.hogwarts.school.controller.StudentController;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;
import ru.hogwarts.school.repository.AvatarRepository;

import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.assertj.core.api.Assertions;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class StudentControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private StudentController studentController;

    @Autowired
    private AvatarRepository avatarRepository;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/student";
        avatarRepository.deleteAll();
        studentRepository.deleteAll();
    }

    @Test
    void contextLoads() {
        Assertions.assertThat(studentController).isNotNull();
    }

    @Test
    void testCreateStudent() {
        Student student = new Student(null, "Harry Potter", 11);
        ResponseEntity<Student> response = restTemplate.postForEntity(baseUrl, student, Student.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getId()).isNotNull();
        Assertions.assertThat(response.getBody().getName()).isEqualTo("Harry Potter");
    }

    @Test
    void testGetStudentInfo() {
        Student saved = studentRepository.save(new Student(null, "Ron Weasley", 11));
        ResponseEntity<Student> response = restTemplate.getForEntity(baseUrl + "/" + saved.getId(), Student.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getName()).isEqualTo("Ron Weasley");
    }

    @Test
    void testEditStudent() {
        Student saved = studentRepository.save(new Student(null, "Hermione", 11));
        saved.setAge(12);

        HttpEntity<Student> entity = new HttpEntity<>(saved);
        ResponseEntity<Student> response = restTemplate.exchange(baseUrl, HttpMethod.PUT, entity, Student.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getAge()).isEqualTo(12);
    }

    @Test
    void testDeleteStudent() {
        Student saved = studentRepository.save(new Student(null, "Draco", 12));
        ResponseEntity<Void> response = restTemplate.exchange(baseUrl + "/" + saved.getId(), HttpMethod.DELETE, null, Void.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(studentRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void testFilterByAge() {
        studentRepository.save(new Student(null, "Harry", 11));
        studentRepository.save(new Student(null, "Ron", 11));
        studentRepository.save(new Student(null, "Luna", 12));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(baseUrl + "/filter?age=11", Student[].class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().length).isEqualTo(2);
    }



}
