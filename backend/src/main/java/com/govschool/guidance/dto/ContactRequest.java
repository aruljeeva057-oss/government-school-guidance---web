package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;

public record ContactRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 190) String email,
        @NotBlank @Size(max = 200) String subject,
        @NotBlank @Size(max = 3000) String message) {}
