package ru.hogwarts.school.controller;


import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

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
class FacultyControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/faculty";
        facultyRepository.deleteAll();
    }

    @Test
    void testCreateFaculty() {
        Faculty faculty = new Faculty(null, "Gryffindor", "Red");
        ResponseEntity<Faculty> response = restTemplate.postForEntity(baseUrl, faculty, Faculty.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getName()).isEqualTo("Gryffindor");
    }

    @Test
    void testGetFacultyInfo() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Slytherin", "Green"));
        ResponseEntity<Faculty> response = restTemplate.getForEntity(baseUrl + "/" + saved.getId(), Faculty.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getColor()).isEqualTo("Green");
    }

    @Test
    void testEditFaculty() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Hufflepuff", "Yellow"));
        saved.setColor("Gold");

        HttpEntity<Faculty> entity = new HttpEntity<>(saved);
        ResponseEntity<Faculty> response = restTemplate.exchange(baseUrl, HttpMethod.PUT, entity, Faculty.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().getColor()).isEqualTo("Gold");
    }

    @Test
    void testDeleteFaculty() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Ravenclaw", "Blue"));
        ResponseEntity<Void> response = restTemplate.exchange(baseUrl + "/" + saved.getId(), HttpMethod.DELETE, null, Void.class);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(facultyRepository.findById(saved.getId())).isEmpty();
    }

}
