package com.elbelkassmi.incidents.repository;

import com.elbelkassmi.incidents.entity.Incident;
import com.elbelkassmi.incidents.entity.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** EntityGraph charge les utilisateurs lies en une seule requete (pas de probleme N+1). */
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    @EntityGraph(attributePaths = {"createdBy", "assignedTo"})
    List<Incident> findByCreatedByIdOrderByIdDesc(Long userId);

    @EntityGraph(attributePaths = {"createdBy", "assignedTo"})
    List<Incident> findByAssignedToIdOrderByIdDesc(Long userId);

    @EntityGraph(attributePaths = {"createdBy", "assignedTo"})
    List<Incident> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"createdBy", "assignedTo"})
    Optional<Incident> findWithUsersById(Long id);

    long countByStatus(Status status);
}
