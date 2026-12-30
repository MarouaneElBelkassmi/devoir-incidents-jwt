package com.elbelkassmi.incidents.dto;

import com.elbelkassmi.incidents.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {
    }

    /** Pas de champ role : le client ne peut pas le choisir. */
    public record RegisterRequest(
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 100, message = "100 caractères maximum") String fullName,
            @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") @Size(max = 150, message = "150 caractères maximum") String email,
            @NotBlank(message = "Le mot de passe est obligatoire") @Size(min = 8, max = 72, message = "Entre 8 et 72 caractères") String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "L'email est obligatoire") String email,
            @NotBlank(message = "Le mot de passe est obligatoire") String password) {
    }

    public record AuthResponse(String token, Role role, String fullName) {
    }
}
