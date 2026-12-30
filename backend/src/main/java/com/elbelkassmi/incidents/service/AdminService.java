package com.elbelkassmi.incidents.service;

import com.elbelkassmi.incidents.dto.UserDtos.Statistics;
import com.elbelkassmi.incidents.dto.UserDtos.UserResponse;
import com.elbelkassmi.incidents.entity.Role;
import com.elbelkassmi.incidents.entity.Status;
import com.elbelkassmi.incidents.entity.User;
import com.elbelkassmi.incidents.exception.ApiException;
import com.elbelkassmi.incidents.repository.IncidentRepository;
import com.elbelkassmi.incidents.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final UserRepository users;
    private final IncidentRepository incidents;
    private final RefreshTokenService refreshTokens;
    private final CurrentUserService currentUser;

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAll(Sort.by("id")).stream().map(UserResponse::of).toList();
    }

    public UserResponse setEnabled(Long id, boolean enabled) {
        User user = users.findById(id).orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
        if (!enabled) {
            if (user.getId().equals(currentUser.get().getId())) {
                throw ApiException.conflict("Vous ne pouvez pas désactiver votre propre compte");
            }
            refreshTokens.revokeAll(user);
        }
        user.setEnabled(enabled);
        return UserResponse.of(user);
    }

    @Transactional(readOnly = true)
    public Statistics statistics() {
        return new Statistics(users.count(), users.countByRole(Role.EMPLOYEE), users.countByRole(Role.TECHNICIAN),
                incidents.count(), incidents.countByStatus(Status.OPEN),
                incidents.countByStatus(Status.IN_PROGRESS), incidents.countByStatus(Status.CLOSED));
    }
}
