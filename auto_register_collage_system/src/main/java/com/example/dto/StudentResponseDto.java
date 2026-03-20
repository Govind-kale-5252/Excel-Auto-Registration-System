package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponseDto {
    
    private Long id;
    private Integer rollNo;
    private String name;
    private String email;
    private String password;
    private String location;
    private String createdAt;
    
    // Constructor without id and createdAt (for new students)
    public StudentResponseDto(Integer rollNo, String name, String email, String password, String location) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.password = password;
        this.location = location;
    }
}