package com.support.model;

/**
 * Priority — enumeration of ticket urgency levels.
 *
 * <p>Each constant carries a display-friendly label returned by {@link #getLabel()}.</p>
 */
public enum Priority {

    /** Lowest urgency; can be addressed when resources allow. */
    LOW("Low"),

    /** Standard urgency; addressed in normal queue order. */
    MEDIUM("Medium"),

    /** Elevated urgency; addressed before LOW and MEDIUM tickets. */
    HIGH("High"),

    /** Highest urgency; requires immediate attention. */
    CRITICAL("Critical");

    // -------------------------------------------------------------------------

    /** Human-readable display label. */
    private final String label;

    /**
     * Enum constructor.
     *
     * @param label display-friendly string for this priority level
     */
    Priority(String label) {
        this.label = label;
    }

    /**
     * Returns a display-friendly string for this priority level.
     *
     * @return label (e.g., {@code "Low"}, {@code "Critical"})
     */
    public String getLabel() {
        return label;
    }
}
