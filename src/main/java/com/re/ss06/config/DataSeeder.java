package com.re.ss06.config;

import com.re.ss06.entity.Course;
import com.re.ss06.repository.CourseRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final CourseRepository courseRepository;

    public DataSeeder(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() > 0) {
            return;
        }

        List<Course> courses = List.of(
                new Course(null, "Java Basic", "Intro to Java programming", 199.0, null),
                new Course(null, "Spring Boot", "Build REST APIs with Spring Boot", 299.0, null),
                new Course(null, "Database MySQL", "Relational database fundamentals", 149.0, null),
                new Course(null, "Web HTML/CSS", "Frontend basics for web", 99.0, null),
                new Course(null, "JavaScript Essentials", "Core JavaScript concepts", 179.0, null)
        );

        courseRepository.saveAll(courses);
    }
}
