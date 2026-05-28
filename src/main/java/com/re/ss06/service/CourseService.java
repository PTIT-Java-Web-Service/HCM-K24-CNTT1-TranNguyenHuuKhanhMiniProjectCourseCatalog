package com.re.ss06.service;

import com.re.ss06.dto.request.CourseCreateRequest;
import com.re.ss06.dto.request.CourseUpdateRequest;
import com.re.ss06.entity.Course;
import com.re.ss06.exception.CourseNotFoundException;
import com.re.ss06.repository.CourseRepository;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final FileStorageService fileStorageService;

    public CourseService(CourseRepository courseRepository, FileStorageService fileStorageService) {
        this.courseRepository = courseRepository;
        this.fileStorageService = fileStorageService;
    }

    public Page<Course> getAll(Pageable pageable) {
        return courseRepository.findAll(pageable);
    }

    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    public Course create(CourseCreateRequest request) {
        Course course = new Course();
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setImageUrl(null);
        return courseRepository.save(course);
    }

    public Course update(Long id, CourseUpdateRequest request) {
        Course course = getById(id);
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        return courseRepository.save(course);
    }

    public Course patch(Long id, Map<String, Object> updates) {
        Course course = getById(id);

        if (updates.containsKey("name")) {
            Object value = updates.get("name");
            if (value == null) {
                throw new IllegalArgumentException("name must not be null");
            }
            String name = value.toString().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            course.setName(name);
        }

        if (updates.containsKey("description")) {
            Object value = updates.get("description");
            course.setDescription(value == null ? null : value.toString());
        }

        if (updates.containsKey("price")) {
            Object value = updates.get("price");
            if (value == null) {
                throw new IllegalArgumentException("price must not be null");
            }
            double price;
            if (value instanceof Number) {
                price = ((Number) value).doubleValue();
            } else {
                try {
                    price = Double.parseDouble(value.toString());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("price must be a number");
                }
            }
            if (price <= 0) {
                throw new IllegalArgumentException("price must be greater than 0");
            }
            course.setPrice(price);
        }

        return courseRepository.save(course);
    }

    public void delete(Long id) {
        Course course = getById(id);
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }
        courseRepository.delete(course);
    }

    public Course uploadImage(Long id, MultipartFile file) {
        Course course = getById(id);
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
        }
        String imageUrl = fileStorageService.storeFile(file);
        course.setImageUrl(imageUrl);
        return courseRepository.save(course);
    }

    public Course deleteImage(Long id) {
        Course course = getById(id);
        if (course.getImageUrl() != null) {
            fileStorageService.deleteFile(course.getImageUrl());
            course.setImageUrl(null);
            return courseRepository.save(course);
        }
        course.setImageUrl(null);
        return courseRepository.save(course);
    }
}
