package com.genaistudio.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LabRequest(
        @NotBlank @Size(max = 8000) String basePrompt,
        @NotEmpty @Size(min = 1, max = 3) List<@NotBlank @Size(max = 4000) String> variants,
        @Size(max = 500) String role,
        @Size(max = 500) String tone,
        @DecimalMin("0.0") @DecimalMax("2.0") Double temperature,
        @Min(32) @Max(4096) Integer maxTokens,
        @Size(max = 12000) String reference
) {}
