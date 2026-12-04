package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 200) String college,
        @Size(max = 255) String achievement,
        @Size(max = 5000) String description,
        @NotBlank @Size(max = 500) @Pattern(regexp = "^https?://\\S+$", message = "must be a valid http(s) URL") String imageUrl,
        @Min(0) @Max(100000) Integer displayOrder) {}
