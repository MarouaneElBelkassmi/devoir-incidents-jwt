package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.UserRepository;
import com.elbelkassmi.incidents.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    /** Utilisateur identifie par le JWT, jamais par un parametre envoye par le client. */
    public User get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails details) {
            return userRepository.findById(details.user().getId())
                    .orElseThrow(() -> ApiException.unauthorized("Authentification requise"));
        }
        throw ApiException.unauthorized("Authentification requise");
    }
}
