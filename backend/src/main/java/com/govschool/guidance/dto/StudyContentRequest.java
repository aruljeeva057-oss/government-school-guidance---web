package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;

public record StudyContentRequest(
        @NotBlank @Size(max = 200) String sectionTitle,
        @NotBlank @Size(max = 20000) String content,
        @Min(0) @Max(100000) Integer displayOrder,
        Boolean active) {}
