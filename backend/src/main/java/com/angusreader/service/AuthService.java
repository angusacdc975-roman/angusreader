package com.angusreader.service;

import com.angusreader.dto.*;
import com.angusreader.exception.ApiException;
import com.angusreader.model.User;
import com.angusreader.repository.UserRepository;
import com.angusreader.security.JwtService;
import com.angusreader.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest req) {
        String username = req.username().trim();
        String email = req.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailOrUsername(email, username)) {
            throw ApiException.badRequest("User already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));

        try {
            user = userRepository.save(user);
        } catch (DuplicateKeyException e) { // гонка між двома одночасними реєстраціями
            throw ApiException.badRequest("User already exists");
        }
        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase(Locale.ROOT))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid credentials"));
        return toAuthResponse(user);
    }

    public UserResponse getProfile(User current) {
        return UserResponse.from(current);
    }

    /** Додає комікс у закладки або прибирає, якщо він уже там. */
    public BookmarksResponse toggleBookmark(String userId, String comicId) {
        ObjectId comicObjectId = IdUtil.toObjectId(comicId, "Invalid comic id");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User not found"));

        if (!user.getBookmarks().remove(comicObjectId)) {
            user.getBookmarks().add(comicObjectId);
        }
        userRepository.save(user);

        return new BookmarksResponse(user.getBookmarks().stream().map(ObjectId::toHexString).toList());
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user.getId()), UserResponse.from(user));
    }
}
