package com.example.dao;
 
import com.example.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StudentDao extends JpaRepository<Student, Long> {
    
    Optional<Student> findByRollNo(Integer rollNo);
    
    Optional<Student> findByEmail(String email);
    
    boolean existsByRollNo(Integer rollNo);
    
    boolean existsByEmail(String email);
}