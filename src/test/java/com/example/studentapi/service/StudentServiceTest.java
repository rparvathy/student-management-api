package com.example.studentapi.service;

import com.example.studentapi.dto.StudentRequest;
import com.example.studentapi.dto.StudentResponse;
import com.example.studentapi.entity.Course;
import com.example.studentapi.entity.Student;
import com.example.studentapi.exception.CourseNotFoundException;
import com.example.studentapi.exception.StudentNotFoundException;
import com.example.studentapi.repository.CourseRepository;
import com.example.studentapi.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void getStudentById_returnsStudent_whenFound() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Athik");
        student.setEmail("athik@test.com");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Athik", response.getName());
        assertEquals("athik@test.com", response.getEmail());
    }

    @Test
    void getStudentById_throwsException_whenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.getStudentById(99L));
    }

    @Test
    void addStudent_savesStudentAndReturnsResponse() {
        StudentRequest request = new StudentRequest();
        request.setName("Rahul");
        request.setEmail("rahul@test.com");

        Student saved = new Student();
        saved.setId(2L);
        saved.setName("Rahul");
        saved.setEmail("rahul@test.com");
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        StudentResponse response = studentService.addStudent(request);

        assertEquals(2L, response.getId());
        assertEquals("Rahul", response.getName());
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    void enrollStudentInCourse_addsCourseToStudent() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Athik");
        Course course = new Course();
        course.setId(1L);
        course.setTitle("Java Backend");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(studentRepository.save(student)).thenReturn(student);

        StudentResponse response = studentService.enrollStudentInCourse(1L, 1L);

        assertTrue(response.getCourseTitles().contains("Java Backend"));
        verify(studentRepository).save(student);
    }

    @Test
    void enrollStudentInCourse_throwsException_whenCourseNotFound() {
        Student student = new Student();
        student.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class,
                () -> studentService.enrollStudentInCourse(1L, 99L));
        verify(studentRepository, never()).save(any());
    }
}