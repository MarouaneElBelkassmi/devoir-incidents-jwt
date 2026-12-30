package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.dto.UserDtos.PasswordRequest;
import com.elbelkassmi.incidents.dto.UserDtos.ProfileRequest;
import com.elbelkassmi.incidents.dto.UserDtos.ProfileUpdateResponse;
import com.elbelkassmi.incidents.dto.UserDtos.UserResponse;
import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.UserRepository;
import com.elbelkassmi.incidents.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private final CurrentUserService currentUser;
    private final UserRepository users;
    private final PasswordPolicy passwords;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;

    @Transactional(readOnly = true)
    public UserResponse get() {
        return UserResponse.of(currentUser.get());
    }

    public ProfileUpdateResponse update(ProfileRequest request) {
        User user = currentUser.get();
        String email = AuthService.normalize(request.email());
        if (!email.equals(user.getEmail()) && users.existsByEmail(email)) {
            throw ApiException.conflict("Email déjà utilisé");
        }
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        users.saveAndFlush(user);
        return new ProfileUpdateResponse(UserResponse.of(user), jwtService.generateToken(user));
    }

    /** Ferme aussi les autres sessions et renvoie un refresh token neuf pour celle-ci. */
    public String changePassword(PasswordRequest request) {
        User user = currentUser.get();
        // 400 et non 401 : la session reste valide, seule la donnee saisie est fausse
        if (!passwords.matches(request.oldPassword(), user.getPassword())) {
            throw ApiException.badRequest("Ancien mot de passe incorrect");
        }
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw ApiException.badRequest("La confirmation ne correspond pas au nouveau mot de passe");
        }
        user.setPassword(passwords.encode(request.newPassword()));
        refreshTokens.revokeAll(user);
        return refreshTokens.create(user);
    }
}
