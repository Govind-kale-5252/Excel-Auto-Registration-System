package com.example.service;

import com.example.dto.StudentRequestDto;
import com.example.dto.StudentResponseDto;
import java.util.List;

public interface StudentService {
    
    StudentResponseDto postStudent(StudentRequestDto studentRequestDto);
    
    List<StudentResponseDto> findAllStudents();
    
    void deleteById(Long id);
    
    StudentResponseDto findById(Long id);
    
    StudentResponseDto findByRollNo(Integer rollNo);
    
    StudentResponseDto updateStudent(Long id, StudentRequestDto studentRequestDto);
    
    StudentResponseDto updateStudentByRollNo(Integer rollNo, StudentRequestDto studentRequestDto);
}