package com.example.controller;

import com.example.dto.StudentRequestDto;
import com.example.dto.StudentResponseDto;
import com.example.dto.UploadResponseDto;
import com.example.service.StudentService;
import com.example.utils.ExcelHelper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcelFile(HttpServletRequest request) {
        
        System.out.println("========== 🔍 DEBUG: REQUEST RECEIVED ==========");
        System.out.println("Request method: " + request.getMethod());
        System.out.println("Content type: " + request.getContentType());
        
        try {
            if (request instanceof MultipartHttpServletRequest) {
                MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
                
                // Get all file names
                Iterator<String> fileNames = multipartRequest.getFileNames();
                MultipartFile file = null;
                
                // Loop through all file names to find the first file
                while (fileNames.hasNext()) {
                    String fileName = fileNames.next();
                    System.out.println("Found parameter name: '" + fileName + "'");
                    
                    // Get the file - this will work even if fileName is empty string
                    MultipartFile tempFile = multipartRequest.getFile(fileName);
                    if (tempFile != null && !tempFile.isEmpty()) {
                        file = tempFile;
                        System.out.println("✅ Found file with parameter name: '" + fileName + "'");
                        System.out.println("   Filename: " + file.getOriginalFilename());
                        break;
                    }
                }
                
                // If still no file found, try getting all files map
                if (file == null) {
                    System.out.println("Trying alternative method...");
                    Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
                    System.out.println("File map keys: " + fileMap.keySet());
                    
                    if (!fileMap.isEmpty()) {
                        // Take the first file from the map
                        String firstKey = fileMap.keySet().iterator().next();
                        file = fileMap.get(firstKey);
                        System.out.println("✅ Found file using fileMap with key: '" + firstKey + "'");
                    }
                }
                
                if (file == null) {
                    return ResponseEntity.badRequest().body("No file found in the request");
                }
                
                // Process the file
                if (file.isEmpty()) {
                    return ResponseEntity.badRequest().body("File is empty");
                }
                
                String fileName = file.getOriginalFilename();
                if (fileName == null || !fileName.endsWith(".xlsx")) {
                    return ResponseEntity.badRequest().body("Please upload .xlsx file only");
                }
                
                List<StudentRequestDto> students = ExcelHelper.parseExcelFile(file.getInputStream());
                
                int successCount = 0;
                int duplicateCount = 0;
                
                for (StudentRequestDto student : students) {
                    try {
                        studentService.postStudent(student);
                        successCount++;
                    } catch (RuntimeException e) {
                        duplicateCount++;
                    }
                }
                
                UploadResponseDto response = new UploadResponseDto();
                response.setTotalRecords(students.size());
                response.setSuccessCount(successCount);
                response.setDuplicateCount(duplicateCount);
                response.setMessage("Upload completed: " + successCount + " successful, " + duplicateCount + " duplicates");
                
                return ResponseEntity.ok(response);
                
            } else {
                return ResponseEntity.badRequest().body("Request is not multipart-enabled");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }
    
    // ============= CRUD OPERATIONS =============
    
    // Create a new student
    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody StudentRequestDto studentRequestDto) {
        try {
            StudentResponseDto createdStudent = studentService.postStudent(studentRequestDto);
            return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Get all students
    @GetMapping
    public ResponseEntity<List<StudentResponseDto>> getAllStudents() {
        return ResponseEntity.ok(studentService.findAllStudents());
    }
    
    // Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        try {
            StudentResponseDto student = studentService.findById(id);
            return ResponseEntity.ok(student);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student not found with id: " + id);
        }
    }
    
    // Get student by roll number
    @GetMapping("/rollno/{rollNo}")
    public ResponseEntity<?> getStudentByRollNo(@PathVariable Integer rollNo) {
        try {
            StudentResponseDto student = studentService.findByRollNo(rollNo);
            return ResponseEntity.ok(student);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student not found with roll number: " + rollNo);
        }
    }
    
    // Update student by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequestDto studentRequestDto) {
        try {
            StudentResponseDto updatedStudent = studentService.updateStudent(id, studentRequestDto);
            return ResponseEntity.ok(updatedStudent);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Update student by roll number
    @PutMapping("/rollno/{rollNo}")
    public ResponseEntity<?> updateStudentByRollNo(@PathVariable Integer rollNo, @Valid @RequestBody StudentRequestDto studentRequestDto) {
        try {
            StudentResponseDto updatedStudent = studentService.updateStudentByRollNo(rollNo, studentRequestDto);
            return ResponseEntity.ok(updatedStudent);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Delete student by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteById(id);
            return ResponseEntity.ok("Student deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student not found with id: " + id);
        }
    }
}