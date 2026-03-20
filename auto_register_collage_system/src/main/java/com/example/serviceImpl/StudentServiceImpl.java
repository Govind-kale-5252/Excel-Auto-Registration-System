package com.example.serviceImpl;

import com.example.dao.StudentDao;
import com.example.dto.StudentRequestDto;
import com.example.dto.StudentResponseDto;
import com.example.entity.Student;
import com.example.service.StudentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {
    
    @Autowired
    private StudentDao studentDao;
    
    @Override
    public StudentResponseDto postStudent(StudentRequestDto studentRequestDto) {
        // Check if roll number already exists
        if (studentDao.existsByRollNo(studentRequestDto.getRollNo())) {
            throw new RuntimeException("Student with roll number " + studentRequestDto.getRollNo() + " already exists");
        }
        
        // Check if email already exists
        if (studentDao.existsByEmail(studentRequestDto.getEmail())) {
            throw new RuntimeException("Student with email " + studentRequestDto.getEmail() + " already exists");
        }
        
        // Convert RequestDto to Entity
        Student student = new Student();
        student.setRollNo(studentRequestDto.getRollNo());
        student.setName(studentRequestDto.getName());
        student.setEmail(studentRequestDto.getEmail());
        student.setPassword(studentRequestDto.getPassword());
        student.setLocation(studentRequestDto.getLocation());
        
        // Save entity
        Student savedStudent = studentDao.save(student);
        
        // Convert Entity to ResponseDto and return
        return convertToResponseDto(savedStudent);
    }
    
    @Override
    public List<StudentResponseDto> findAllStudents() {
        return studentDao.findAll()
                .stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public void deleteById(Long id) {
        if (!studentDao.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentDao.deleteById(id);
    }
    
    @Override
    public StudentResponseDto findById(Long id) {
        Student student = studentDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
        return convertToResponseDto(student);
    }
    
    @Override
    public StudentResponseDto findByRollNo(Integer rollNo) {
        Student student = studentDao.findByRollNo(rollNo)
                .orElseThrow(() -> new RuntimeException("Student not found with roll number: " + rollNo));
        return convertToResponseDto(student);
    }
    
    @Override
    public StudentResponseDto updateStudent(Long id, StudentRequestDto studentRequestDto) {
        Student existingStudent = studentDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));
        
        // Check if new roll number already exists (if changed)
        if (!existingStudent.getRollNo().equals(studentRequestDto.getRollNo()) && 
        		studentDao.existsByRollNo(studentRequestDto.getRollNo())) {
            throw new RuntimeException("Student with roll number " + studentRequestDto.getRollNo() + " already exists");
        }
        
        // Check if new email already exists (if changed)
        if (!existingStudent.getEmail().equals(studentRequestDto.getEmail()) && 
        		studentDao.existsByEmail(studentRequestDto.getEmail())) {
            throw new RuntimeException("Student with email " + studentRequestDto.getEmail() + " already exists");
        }
        
        // Update fields
        existingStudent.setRollNo(studentRequestDto.getRollNo());
        existingStudent.setName(studentRequestDto.getName());
        existingStudent.setEmail(studentRequestDto.getEmail());
        existingStudent.setPassword(studentRequestDto.getPassword());
        existingStudent.setLocation(studentRequestDto.getLocation());
        
        Student updatedStudent = studentDao.save(existingStudent);
        return convertToResponseDto(updatedStudent);
    }
    
    @Override
    public StudentResponseDto updateStudentByRollNo(Integer rollNo, StudentRequestDto studentRequestDto) {
        Student existingStudent = studentDao.findByRollNo(rollNo)
                .orElseThrow(() -> new RuntimeException("Student not found with roll number: " + rollNo));
        
        // Check if new email already exists (if changed)
        if (!existingStudent.getEmail().equals(studentRequestDto.getEmail()) && 
        		studentDao.existsByEmail(studentRequestDto.getEmail())) {
            throw new RuntimeException("Student with email " + studentRequestDto.getEmail() + " already exists");
        }
        
        // Update fields (keeping the same roll number)
        existingStudent.setName(studentRequestDto.getName());
        existingStudent.setEmail(studentRequestDto.getEmail());
        existingStudent.setPassword(studentRequestDto.getPassword());
        existingStudent.setLocation(studentRequestDto.getLocation());
        
        Student updatedStudent = studentDao.save(existingStudent);
        return convertToResponseDto(updatedStudent);
    }
    
    // Helper method to convert Entity to ResponseDto
    private StudentResponseDto convertToResponseDto(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setRollNo(student.getRollNo());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setPassword(student.getPassword());
        dto.setLocation(student.getLocation());
        dto.setCreatedAt(student.getCreatedAt() != null ? student.getCreatedAt().toString() : null);
        return dto;
    }
}