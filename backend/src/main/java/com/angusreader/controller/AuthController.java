package com.angusreader.controller;

import com.angusreader.dto.*;
import com.angusreader.model.User;
import com.angusreader.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Тонкий шар: приймає HTTP-запит, делегує сервісу, формує HTTP-відповідь. */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal User user) {
        return new MeResponse(authService.getProfile(user));
    }

    @PostMapping("/bookmark/{comicId}")
    public BookmarksResponse toggleBookmark(@AuthenticationPrincipal User user,
                                            @PathVariable String comicId) {
        return authService.toggleBookmark(user.getId(), comicId);
    }
}
