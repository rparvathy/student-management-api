package com.example.studentapi.service;

import com.example.studentapi.dto.CourseRequest;
import com.example.studentapi.dto.CourseResponse;
import com.example.studentapi.entity.Course;
import com.example.studentapi.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CourseResponse addCourse(CourseRequest request) {
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setInstructor(request.getInstructor());
        return toResponse(courseRepository.save(course));
    }

    private CourseResponse toResponse(Course course) {
        CourseResponse response = new CourseResponse();
        response.setId(course.getId());
        response.setTitle(course.getTitle());
        response.setInstructor(course.getInstructor());
        return response;
    }
}