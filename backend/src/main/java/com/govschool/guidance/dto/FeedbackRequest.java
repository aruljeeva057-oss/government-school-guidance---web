package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;

public record FeedbackRequest(
        @NotBlank @Size(max = 120) String studentName,
        @Email @Size(max = 190) String email,
        @NotBlank @Size(max = 3000) String message,
        @Min(1) @Max(5) Integer rating) {}
