package com.angusreader.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Invalid credentials") String email,
        @NotBlank(message = "Invalid credentials") String password) {}
