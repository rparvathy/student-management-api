package com.example.studentapi.dto;

import lombok.Data;

@Data
public class CourseResponse {

    private Long id;
    private String title;
    private String instructor;
}