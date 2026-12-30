package com.elbelkassmi.incidents.dto;

import com.elbelkassmi.incidents.entity.Role;
import com.elbelkassmi.incidents.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class UserDtos {
    private UserDtos() {
    }

    /** Le mot de passe, meme hache, n'est jamais renvoye. */
    public record UserResponse(Long id, String fullName, String email, Role role, boolean enabled, LocalDateTime createdAt) {
        public static UserResponse of(User u) {
            return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isEnabled(), u.getCreatedAt());
        }
    }

    public record UserSummary(Long id, String fullName) {
        public static UserSummary of(User u) {
            return u == null ? null : new UserSummary(u.getId(), u.getFullName());
        }
    }

    public record ProfileRequest(
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 100, message = "100 caractères maximum") String fullName,
            @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150, message = "150 caractères maximum") String email) {
    }

    /** L'email est le sujet du JWT : un nouveau token accompagne donc le profil modifie. */
    public record ProfileUpdateResponse(UserResponse profile, String token) {
    }

    public record PasswordRequest(
            @NotBlank(message = "L'ancien mot de passe est obligatoire") String oldPassword,
            @NotBlank(message = "Le nouveau mot de passe est obligatoire") @Size(min = 8, max = 72, message = "Entre 8 et 72 caractères") String newPassword,
            @NotBlank(message = "La confirmation est obligatoire") String confirmPassword) {
    }

    public record Statistics(long totalUsers, long employees, long technicians,
                             long totalIncidents, long open, long inProgress, long closed) {
    }
}
