package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.SiteLinkRequest;
import com.govschool.guidance.entity.SiteLink;
import com.govschool.guidance.service.SiteLinkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SiteLinkController {
    private final SiteLinkService service;
    public SiteLinkController(SiteLinkService service) { this.service = service; }

    @GetMapping("/api/site-links")
    public ApiResponse<List<SiteLink>> active() { return ApiResponse.ok(service.findActive()); }

    @GetMapping("/api/admin/site-links")
    public ApiResponse<List<SiteLink>> all() { return ApiResponse.ok(service.findAll()); }

    @PostMapping("/api/admin/site-links")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SiteLink> create(@Valid @RequestBody SiteLinkRequest r) {
        return ApiResponse.ok("Link created", service.create(r));
    }

    @PutMapping("/api/admin/site-links/{id}")
    public ApiResponse<SiteLink> update(@PathVariable Long id, @Valid @RequestBody SiteLinkRequest r) {
        return ApiResponse.ok("Link updated", service.update(id, r));
    }
}
