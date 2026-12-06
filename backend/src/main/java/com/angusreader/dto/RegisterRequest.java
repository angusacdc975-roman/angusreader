package com.angusreader.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank(message = "All fields required") String username,
        @NotBlank(message = "All fields required") String email,
        @NotBlank(message = "All fields required") String password) {}
