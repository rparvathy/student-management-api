package com.example.studentapi.service;

import com.example.studentapi.dto.PagedResponse;
import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.Course;
import com.example.studentapi.entity.Student;
import com.example.studentapi.exception.CourseNotFoundException;
import com.example.studentapi.exception.StudentNotFoundException;
import com.example.studentapi.repository.CourseRepository;
import com.example.studentapi.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getAllStudents(Pageable pageable) {
        Page<Student> studentPage = studentRepository.findAll(pageable);

        List<StudentResponse> content = studentPage.getContent()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content,
                studentPage.getNumber(),
                studentPage.getSize(),
                studentPage.getTotalElements(),
                studentPage.getTotalPages(),
                studentPage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return toResponse(student);
    }
    @Transactional
    public StudentResponse addStudent(StudentRequest request) {
        Student student = new Student();
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        student.setName(request.getName());
        student.setEmail(request.getEmail());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public String deleteStudent(Long id) {
        studentRepository.deleteById(id);
        return "Student with id " + id + " deleted successfully";
    }

    @Transactional
    public StudentResponse enrollStudentInCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));
        student.getCourses().add(course);
        return toResponse(studentRepository.save(student));
    }

    // Converts a Student entity into a StudentResponse DTO
    private StudentResponse toResponse(Student student) {
        StudentResponse response = new StudentResponse();
        response.setId(student.getId());
        response.setName(student.getName());
        response.setEmail(student.getEmail());
        response.setCourseTitles(
                student.getCourses()
                        .stream()
                        .map(Course::getTitle)
                        .collect(Collectors.toSet())
        );
        return response;
    }
}