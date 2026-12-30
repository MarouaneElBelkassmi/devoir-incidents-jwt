package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.dto.AuthDtos.AuthResponse;
import com.elbelkassmi.incidents.dto.AuthDtos.LoginRequest;
import com.elbelkassmi.incidents.dto.AuthDtos.RegisterRequest;
import com.elbelkassmi.incidents.dto.UserDtos.UserResponse;
import com.elbelkassmi.incidents.entity.Role;
import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.UserRepository;
import com.elbelkassmi.incidents.security.AppUserDetails;
import com.elbelkassmi.incidents.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    public record Session(AuthResponse response, String refreshToken) {
    }

    private final UserRepository users;
    private final PasswordPolicy passwords;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;

    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("Email déjà utilisé");
        }
        User user = new User(request.fullName().trim(), email, passwords.encode(request.password()), Role.EMPLOYEE);
        return UserResponse.of(users.saveAndFlush(user));
    }

    public Session login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalize(request.email()), request.password()));
        return openSession(((AppUserDetails) authentication.getPrincipal()).user());
    }

    public Session refresh(String refreshToken) {
        return openSession(refreshTokens.consume(refreshToken));
    }

    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    private Session openSession(User user) {
        return new Session(new AuthResponse(jwtService.generateToken(user), user.getRole(), user.getFullName()),
                refreshTokens.create(user));
    }

    static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
