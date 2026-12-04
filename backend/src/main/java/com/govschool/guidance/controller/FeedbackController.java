package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.FeedbackRequest;
import com.govschool.guidance.entity.Feedback;
import com.govschool.guidance.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class FeedbackController {
    private final MessageService service;
    public FeedbackController(MessageService service) { this.service = service; }

    @PostMapping("/api/feedback")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> submit(@Valid @RequestBody FeedbackRequest r) {
        service.saveFeedback(r);
        return ApiResponse.ok("Thank you for your feedback!", null);
    }

    @GetMapping("/api/admin/feedback")
    public ApiResponse<List<Feedback>> all() { return ApiResponse.ok(service.allFeedback()); }

    @DeleteMapping("/api/admin/feedback/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.deleteFeedback(id);
        return ApiResponse.ok("Feedback deleted", null);
    }
}
