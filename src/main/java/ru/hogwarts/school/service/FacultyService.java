package ru.hogwarts.school.service;

import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.model.Student;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Collection;
import java.util.Comparator;


@Service
public class FacultyService {

    private static final Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public Faculty createFaculty(Faculty faculty) {
        logger.info("Был вызван метод для создания факультета");
        faculty.setId(null);
        return facultyRepository.save(faculty);
    }

    public Faculty findFaculty(Long id) {
        logger.info("Был вызван метод для поиска факультета по id = {}", id);
        return facultyRepository.findById(id).orElseGet(() -> {
            logger.error("Факультет с id = {} не найден в базе данных", id);
            return null;
        });
    }

    public Faculty editFaculty(Faculty faculty) {
        logger.info("Был вызван метод для изменения данных факультета");
        if (!facultyRepository.existsById(faculty.getId())) {
            logger.error("Не удалось изменить данные. Факультет с id = {} отсутствует в базе", faculty.getId());
            return null;
        }
        return facultyRepository.save(faculty);
    }

    public Faculty deleteFaculty(Long id) {
        logger.info("Был вызван метод для удаления факультета с id = {}", id);
        Faculty faculty = findFaculty(id);
        if (faculty != null) {
            facultyRepository.deleteById(id);
        } else {
            logger.warn("Удаление отменено. Факультет с id = {} не существует", id);
        }
        return faculty;
    }

    public List<Faculty> filterByColor(String color) {
        logger.info("Был вызван метод фильтрации факультетов по цвету = {}", color);
        if (color == null || color.isBlank()) {
            logger.warn("Передан пустой цвет для фильтрации факультетов");
        }
        return facultyRepository.findByColorIgnoreCase(color);
    }

    public List<Faculty> findByNameOrColor(String search) {
        logger.info("Был вызван метод поиска факультетов по имени или цвету с запросом: {}", search);
        return facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(search, search);
    }

    public Collection<Student> getStudentsByFacultyId(Long facultyId) {
        logger.info("Был вызван метод для получения списка студентов факультета с id = {}", facultyId);
        Faculty faculty = findFaculty(facultyId);
        if (faculty == null) {
            logger.error("Не удалось получить список студентов. Факультет с id = {} не найден", facultyId);
            return null;
        }
        return faculty.getStudents();
    }

    public String getLongestFacultyName() {
        logger.info("Был вызван метод для поиска самого длинного названия факультета");

        return facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .filter(name -> name != null && !name.isBlank())
                .max(Comparator.comparingInt(String::length))
                .orElse("Факультеты не найдены");
    }

}
