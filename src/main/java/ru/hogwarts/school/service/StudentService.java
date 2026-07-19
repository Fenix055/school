package ru.hogwarts.school.service;

import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;
import ru.hogwarts.school.model.Faculty;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        logger.info("Был вызван метод для создания студента");
        if (student == null) {
            logger.warn("Попытка создать студента с пустыми данными");
            return null;
        }

        student.setId(null);
        return studentRepository.save(student);
    }

    public Student findStudent(Long id) {
        logger.info("Был вызван метод для поиска студента по id = {}", id);
        logger.debug("Отправка запроса в базу данных для студента с ID: {}", id);

        return studentRepository.findById(id).orElseGet(() -> {
            logger.error("Студент с id = {} не найден в базе данных", id);
            return null;
        });
    }

    public Student editStudent(Student student) {
        logger.info("Был вызван метод для изменения данных студента");
        if (student == null || student.getId() == null) {
            logger.warn("Переданы некорректные данные для редактирования студента");
            return null;
        }
        if (!studentRepository.existsById(student.getId())) {
            logger.error("Не удалось изменить данные. Студент с id = {} отсутствует в базе", student.getId());
            return null;
        }
        return studentRepository.save(student);
    }

    public Student deleteStudent(Long id) {
        logger.info("Был вызван метод для удаления студента с id = {}", id);
        Student student = findStudent(id);

        if (student != null) {
            studentRepository.deleteById(id);
            logger.debug("Студент с id = {} успешно удален из базы данных", id);
        } else {
            logger.warn("Удаление отменено. Студент с id = {} не существует", id);
        }
        return student;
    }

    public List<Student> filterByAge(int age) {
        logger.info("Был вызван метод фильтрации студентов по возрасту = {}", age);
        return studentRepository.findByAge(age);
    }

    public List<Student> findByAgeBetween(int min, int max) {
        logger.info("Был вызван метод поиска студентов в промежутке возраста от {} до {}", min, max);
        if (min > max) {
            logger.warn("Некорректные границы фильтрации: минимальный возраст ({}) больше максимального ({})", min, max);
        }
        return studentRepository.findByAgeBetween(min, max);
    }

    public Faculty getFacultyByStudentId(Long studentId) {
        logger.info("Был вызван метод для получения факультета студента с id = {}", studentId);
        Student student = findStudent(studentId);
        if (student == null) {
            logger.error("Не удалось получить факультет. Студент с id = {} не найден", studentId);
            return null;
        }
        return student.getFaculty();
    }

    public Long getCountOfAllStudents() {
        logger.info("Был вызван метод для получения общего количества студентов в школе");
        Long count = studentRepository.getCountOfAllStudents();
        logger.debug("Текущее количество студентов в базе данных: {}", count);
        return count;
    }

    public Double getAverageAgeOfStudents() {
        logger.info("Был вызван метод для получения среднего возраста студентов");
        Double avgAge = studentRepository.getAverageAgeOfStudents();
        logger.debug("Рассчитанный средний возраст студентов: {}", avgAge);
        return avgAge;
    }

    public List<Student> getLastFiveStudents() {
        logger.info("Был вызван метод для получения пяти последних добавленных студентов");
        return studentRepository.getLastFiveStudents();
    }

    public List<String> getAllNamesStartingWithA() {
        logger.info("Был вызван метод для получения отсортированных имен студентов на букву 'А'");

        return studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && name.toUpperCase().startsWith("А"))
                .map(String::toUpperCase)
                .sorted()
                .toList();
    }

    public Double getAverageAgeStreams() {
        logger.info("Был вызван метод для расчета среднего возраста студентов с помощью Stream API");

        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }

}
