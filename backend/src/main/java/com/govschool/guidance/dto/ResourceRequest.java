package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record ResourceRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        @NotBlank @Pattern(regexp = "ENTRANCE_PDF|APP|YOUTUBE|INSTAGRAM|OTHER", message = "invalid category") String category,
        @NotBlank @Pattern(regexp = "PDF|APP|YOUTUBE_CHANNEL|INSTAGRAM|LINK", message = "invalid resource type") String resourceType,
        @NotBlank @Size(max = 600) @Pattern(regexp = "^https?://\\S+$", message = "must be a valid http(s) URL") String resourceUrl,
        Set<@Pattern(regexp = "MATHEMATICS|PHYSICS|CHEMISTRY|GENERAL", message = "invalid subject") String> subjects,
        Boolean active) {}
