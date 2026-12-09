package com.example.studentapi.controller;

import com.example.studentapi.dto.CourseRequest;
import com.example.studentapi.dto.CourseResponse;
import com.example.studentapi.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses();
    }

    @PostMapping
    public CourseResponse addCourse(@Valid @RequestBody CourseRequest request) {
        return courseService.addCourse(request);
    }
}