package com.elbelkassmi.incidents.dto;

import com.elbelkassmi.incidents.dto.UserDtos.UserSummary;
import com.elbelkassmi.incidents.entity.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class IncidentDtos {
    private IncidentDtos() {
    }

    public record IncidentRequest(
            @NotBlank(message = "Le titre est obligatoire") @Size(max = 150, message = "150 caractères maximum") String title,
            @NotBlank(message = "La description est obligatoire") @Size(max = 2000, message = "2000 caractères maximum") String description,
            @NotNull(message = "La catégorie est obligatoire") Category category,
            @NotNull(message = "La priorité est obligatoire") Priority priority) {
    }

    public record StatusRequest(@NotNull(message = "Le statut est obligatoire") Status status) {
    }

    public record CommentRequest(
            @NotBlank(message = "La note est obligatoire") @Size(max = 1000, message = "1000 caractères maximum") String content) {
    }

    public record IncidentResponse(Long id, String title, String description, Category category, Priority priority,
                                   Status status, LocalDateTime createdAt, LocalDateTime updatedAt,
                                   UserSummary createdBy, UserSummary assignedTo) {
        public static IncidentResponse of(Incident i) {
            return new IncidentResponse(i.getId(), i.getTitle(), i.getDescription(), i.getCategory(), i.getPriority(),
                    i.getStatus(), i.getCreatedAt(), i.getUpdatedAt(),
                    UserSummary.of(i.getCreatedBy()), UserSummary.of(i.getAssignedTo()));
        }
    }

    public record HistoryResponse(HistoryType type, String detail, String author, LocalDateTime createdAt) {
        public static HistoryResponse of(IncidentHistory h) {
            return new HistoryResponse(h.getType(), h.getDetail(), h.getAuthor().getFullName(), h.getCreatedAt());
        }
    }

    public record CommentResponse(Long id, String content, String author, LocalDateTime createdAt) {
        public static CommentResponse of(IncidentComment c) {
            return new CommentResponse(c.getId(), c.getContent(), c.getAuthor().getFullName(), c.getCreatedAt());
        }
    }

    public record IncidentDetails(IncidentResponse incident, List<HistoryResponse> history,
                                  List<CommentResponse> comments, List<Status> allowedStatuses, boolean canComment) {
    }
}
