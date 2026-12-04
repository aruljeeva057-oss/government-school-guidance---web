package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.StudentRequest;
import com.govschool.guidance.entity.Student;
import com.govschool.guidance.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @GetMapping("/api/students")
    public ApiResponse<List<Student>> all() { return ApiResponse.ok(service.findAll()); }

    @GetMapping("/api/students/{id}")
    public ApiResponse<Student> one(@PathVariable Long id) { return ApiResponse.ok(service.get(id)); }

    @PostMapping("/api/admin/students")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Student> create(@Valid @RequestBody StudentRequest r) {
        return ApiResponse.ok("Student created", service.create(r));
    }

    @PutMapping("/api/admin/students/{id}")
    public ApiResponse<Student> update(@PathVariable Long id, @Valid @RequestBody StudentRequest r) {
        return ApiResponse.ok("Student updated", service.update(id, r));
    }

    @DeleteMapping("/api/admin/students/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Student deleted", null);
    }
}
