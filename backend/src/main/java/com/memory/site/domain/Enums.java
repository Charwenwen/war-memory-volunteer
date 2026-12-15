package com.memory.site.domain;

public final class Enums {
    private Enums() {}

    public enum Role {
        ADMIN,
        VOLUNTEER,
        ORGANIZER
    }

    public enum ActivityStatus {
        PENDING_ADMIN,
        APPROVED,
        REJECTED,
        CANCELLED
    }

    public enum ReviewStatus {
        PENDING_ORGANIZER,
        APPROVED,
        REJECTED
    }
}
