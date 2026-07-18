package ru.hogwarts.school.Controller;

import ru.hogwarts.school.controller.StudentController;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;
import ru.hogwarts.school.service.AvatarService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import org.mockito.Mockito;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private AvatarService avatarService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCreateStudent() throws Exception {
        Student student = new Student(null, "Test 1", 11);
        Student savedStudent = new Student(1L, "Test 1", 11);

        Mockito.when(studentService.createStudent(Mockito.any(Student.class))).thenReturn(savedStudent);

        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test 1"));
    }

    @Test
    void testGetStudentInfo() throws Exception {
        Student student = new Student(1L, "Test 2", 11);
        Mockito.when(studentService.findStudent(1L)).thenReturn(student);

        mockMvc.perform(get("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test 2"));
    }

    @Test
    void testEditStudent() throws Exception {
        Student student = new Student(1L, "Test 3", 12);
        Mockito.when(studentService.editStudent(Mockito.any(Student.class))).thenReturn(student);

        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(12));
    }

    @Test
    void testDeleteStudent() throws Exception {
        Student student = new Student(1L, "Test 4", 11);
        Mockito.when(studentService.deleteStudent(1L)).thenReturn(student);

        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testFilterByAge() throws Exception {
        List<Student> list = List.of(new Student(1L, "1", 11));
        Mockito.when(studentService.filterByAge(11)).thenReturn(list);

        mockMvc.perform(get("/student/filter").param("age", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("1"));
    }


}
