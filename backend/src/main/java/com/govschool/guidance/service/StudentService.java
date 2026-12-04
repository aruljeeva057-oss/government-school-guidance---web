package com.govschool.guidance.service;

import com.govschool.guidance.dto.StudentRequest;
import com.govschool.guidance.entity.Student;
import com.govschool.guidance.exception.ResourceNotFoundException;
import com.govschool.guidance.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudentService {
    private final StudentRepository repo;
    public StudentService(StudentRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<Student> findAll() { return repo.findAllByOrderByDisplayOrderAscIdAsc(); }

    @Transactional(readOnly = true)
    public Student get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    @Transactional
    public Student create(StudentRequest r) { return repo.save(apply(new Student(), r)); }

    @Transactional
    public Student update(Long id, StudentRequest r) { return repo.save(apply(get(id), r)); }

    @Transactional
    public void delete(Long id) { repo.delete(get(id)); }

    private Student apply(Student s, StudentRequest r) {
        s.setName(r.name().trim());
        s.setCollege(blankToNull(r.college()));
        s.setAchievement(blankToNull(r.achievement()));
        s.setDescription(blankToNull(r.description()));
        s.setImageUrl(r.imageUrl().trim());
        s.setDisplayOrder(r.displayOrder() == null ? 0 : r.displayOrder());
        return s;
    }

    static String blankToNull(String v) { return v == null || v.isBlank() ? null : v.trim(); }
}
