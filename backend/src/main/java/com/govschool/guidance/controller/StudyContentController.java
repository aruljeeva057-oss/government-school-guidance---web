package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.StudyContentRequest;
import com.govschool.guidance.entity.StudyContent;
import com.govschool.guidance.service.StudyContentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class StudyContentController {
    private final StudyContentService service;
    public StudyContentController(StudyContentService service) { this.service = service; }

    @GetMapping("/api/study-content")
    public ApiResponse<List<StudyContent>> active() { return ApiResponse.ok(service.findActive()); }

    @GetMapping("/api/study-content/{id}")
    public ApiResponse<StudyContent> one(@PathVariable Long id) { return ApiResponse.ok(service.getActive(id)); }

    @GetMapping("/api/admin/study-content")
    public ApiResponse<List<StudyContent>> all() { return ApiResponse.ok(service.findAll()); }

    @PostMapping("/api/admin/study-content")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StudyContent> create(@Valid @RequestBody StudyContentRequest r) {
        return ApiResponse.ok("Section created", service.create(r));
    }

    @PutMapping("/api/admin/study-content/{id}")
    public ApiResponse<StudyContent> update(@PathVariable Long id, @Valid @RequestBody StudyContentRequest r) {
        return ApiResponse.ok("Section updated", service.update(id, r));
    }
}
