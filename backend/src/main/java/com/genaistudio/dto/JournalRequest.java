package com.genaistudio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JournalRequest(@NotBlank @Size(max = 10000) String reflection) {}
