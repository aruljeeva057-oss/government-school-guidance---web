package com.govschool.guidance.dto;

import jakarta.validation.constraints.*;

public record SiteLinkRequest(
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-Z0-9_]+$", message = "use capital letters, numbers and underscore only") String linkKey,
        @NotBlank @Size(max = 100) String label,
        @NotBlank @Size(max = 600) @Pattern(regexp = "^https?://\\S+$", message = "must be a valid http(s) URL") String url,
        Boolean active) {}
