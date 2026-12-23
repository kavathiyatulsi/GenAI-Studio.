package com.genaistudio.dto;

import jakarta.validation.constraints.*;

public record GenerationRequest(
        @NotBlank @Size(max = 8000) String prompt,
        @Size(max = 500) String role,
        @Size(max = 500) String tone,
        @DecimalMin("0.0") @DecimalMax("2.0") Double temperature,
        @Min(32) @Max(4096) Integer maxTokens,
        @Size(max = 12000) String reference
) {}
