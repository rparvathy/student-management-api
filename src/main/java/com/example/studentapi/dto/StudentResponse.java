package com.example.studentapi.dto;

import lombok.Data;

import java.util.Set;

@Data
public class StudentResponse {

    private Long id;
    private String name;
    private String email;
    private Set<String> courseTitles;
}