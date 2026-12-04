package com.govschool.guidance.repository;

import com.govschool.guidance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findAllByOrderByDisplayOrderAscIdAsc();
}
