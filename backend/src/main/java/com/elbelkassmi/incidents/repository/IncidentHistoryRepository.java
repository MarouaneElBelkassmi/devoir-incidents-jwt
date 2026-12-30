package com.elbelkassmi.incidents.repository;

import com.elbelkassmi.incidents.entity.IncidentHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {
    @EntityGraph(attributePaths = "author")
    List<IncidentHistory> findByIncidentIdOrderByIdAsc(Long incidentId);
}
