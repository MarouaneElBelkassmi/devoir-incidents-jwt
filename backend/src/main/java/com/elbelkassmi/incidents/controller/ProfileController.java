package com.elbelkassmi.incidents.controller;

import com.elbelkassmi.incidents.dto.UserDtos.PasswordRequest;
import com.elbelkassmi.incidents.dto.UserDtos.ProfileRequest;
import com.elbelkassmi.incidents.dto.UserDtos.ProfileUpdateResponse;
import com.elbelkassmi.incidents.dto.UserDtos.UserResponse;
import com.elbelkassmi.incidents.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final RefreshCookie refreshCookie;

    @GetMapping
    public UserResponse get() {
        return profileService.get();
    }

    @PutMapping
    public ProfileUpdateResponse update(@Valid @RequestBody ProfileRequest request) {
        return profileService.update(request);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        String refreshToken = profileService.changePassword(request);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, refreshCookie.create(refreshToken)).build();
    }
}
