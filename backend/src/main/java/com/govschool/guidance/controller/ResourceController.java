package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.ResourceRequest;
import com.govschool.guidance.entity.Resource;
import com.govschool.guidance.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ResourceController {
    private final ResourceService service;
    public ResourceController(ResourceService service) { this.service = service; }

    // ---- public: active resources only ----
    @GetMapping("/api/resources")
    public ApiResponse<List<Resource>> active() { return ApiResponse.ok(service.findActive()); }

    @GetMapping("/api/resources/category/{category}")
    public ApiResponse<List<Resource>> byCategory(@PathVariable String category) {
        return ApiResponse.ok(service.findByCategory(category));
    }

    @GetMapping("/api/resources/subject/{subject}")
    public ApiResponse<List<Resource>> bySubject(@PathVariable String subject) {
        return ApiResponse.ok(service.findBySubject(subject));
    }

    // ---- admin: everything, including inactive ----
    @GetMapping("/api/admin/resources")
    public ApiResponse<List<Resource>> all() { return ApiResponse.ok(service.findAll()); }

    @PostMapping("/api/admin/resources")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Resource> create(@Valid @RequestBody ResourceRequest r) {
        return ApiResponse.ok("Resource created", service.create(r));
    }

    @PutMapping("/api/admin/resources/{id}")
    public ApiResponse<Resource> update(@PathVariable Long id, @Valid @RequestBody ResourceRequest r) {
        return ApiResponse.ok("Resource updated", service.update(id, r));
    }

    @DeleteMapping("/api/admin/resources/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok("Resource deleted", null);
    }
}
