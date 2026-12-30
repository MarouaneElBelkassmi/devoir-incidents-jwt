package com.elbelkassmi.incidents.entity;

import java.util.Set;

public enum Status {
    OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED;

    /** Changements autorises par PUT /status. OPEN -> ASSIGNED se fait uniquement par l'affectation. */
    public Set<Status> nextStatuses() {
        return switch (this) {
            case OPEN, CLOSED -> Set.of();
            case ASSIGNED -> Set.of(IN_PROGRESS);
            case IN_PROGRESS -> Set.of(RESOLVED);
            case RESOLVED -> Set.of(IN_PROGRESS, CLOSED);
        };
    }
}
