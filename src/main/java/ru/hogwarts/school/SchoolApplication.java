package ru.hogwarts.school;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SchoolApplication {

	public static void main(String[] args) {

        try {
            SpringApplication.run(SchoolApplication.class, args);
        } catch (Exception e) {
            e.printStackTrace(); // Это выведет реальную ошибку в консоль красным текстом
        }
	}

}
