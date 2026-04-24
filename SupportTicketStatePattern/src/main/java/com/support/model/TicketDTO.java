package com.support.model;

import java.time.format.DateTimeFormatter;

/**
 * TicketDTO — Data Transfer Object used to carry ticket data between
 * the service/servlet layer and the client.
 *
 * <p>Intentionally free of business logic (SRP). Provides a {@link #toJson()}
 * method that manually builds a JSON string without any external library.</p>
 */
public class TicketDTO {

    /** Date/time format used when serializing timestamps to JSON. */
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    /** Unique ticket identifier. */
    private String ticketId;

    /** Short description of the issue. */
    private String title;

    /** Detailed description of the issue. */
    private String description;

    /** Name of the user who reported the issue. */
    private String reportedBy;

    /** Name of the assigned agent (nullable). */
    private String agentName;

    /** Reason the ticket is on hold (nullable). */
    private String holdReason;

    /** Resolution text (nullable). */
    private String resolution;

    /** Priority label string (e.g., {@code "High"}). */
    private String priority;

    /** Current state name (e.g., {@code "OPEN"}, {@code "IN_PROGRESS"}). */
    private String stateName;

    /** Formatted creation timestamp. */
    private String createdAt;

    /** Formatted last-update timestamp. */
    private String updatedAt;

    /** Last message or note associated with the ticket (nullable). */
    private String lastMessage;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /** No-arg constructor. */
    public TicketDTO() {}

    /**
     * Full constructor.
     *
     * @param ticketId    unique identifier
     * @param title       short description
     * @param description detailed description
     * @param reportedBy  reporter name
     * @param agentName   assigned agent name (nullable)
     * @param holdReason  hold reason (nullable)
     * @param resolution  resolution text (nullable)
     * @param priority    priority label string
     * @param stateName   current state name
     * @param createdAt   formatted creation timestamp
     * @param updatedAt   formatted last-update timestamp
     * @param lastMessage last note or message (nullable)
     */
    public TicketDTO(String ticketId, String title, String description,
                     String reportedBy, String agentName, String holdReason,
                     String resolution, String priority, String stateName,
                     String createdAt, String updatedAt, String lastMessage) {
        this.ticketId    = ticketId;
        this.title       = title;
        this.description = description;
        this.reportedBy  = reportedBy;
        this.agentName   = agentName;
        this.holdReason  = holdReason;
        this.resolution  = resolution;
        this.priority    = priority;
        this.stateName   = stateName;
        this.createdAt   = createdAt;
        this.updatedAt   = updatedAt;
        this.lastMessage = lastMessage;
    }

    // -------------------------------------------------------------------------
    // JSON serialization
    // -------------------------------------------------------------------------

    /**
     * Manually builds and returns a JSON string representation of this DTO.
     *
     * <p>Dates are formatted using the pattern {@code yyyy-MM-dd HH:mm:ss}.
     * Nullable fields are serialized as JSON {@code null} when absent.</p>
     *
     * @return JSON string
     */
    public String toJson() {
        return "{"
             + jsonField("ticketId",    ticketId)    + ","
             + jsonField("title",       title)       + ","
             + jsonField("description", description) + ","
             + jsonField("reportedBy",  reportedBy)  + ","
             + jsonField("agentName",   agentName)   + ","
             + jsonField("holdReason",  holdReason)  + ","
             + jsonField("resolution",  resolution)  + ","
             + jsonField("priority",    priority)    + ","
             + jsonField("stateName",   stateName)   + ","
             + jsonField("createdAt",   createdAt)   + ","
             + jsonField("updatedAt",   updatedAt)   + ","
             + jsonField("lastMessage", lastMessage)
             + "}";
    }

    /**
     * Formats a single JSON key-value pair.
     * Strings are escaped and quoted; {@code null} values become JSON {@code null}.
     *
     * @param key   JSON field name
     * @param value field value (may be {@code null})
     * @return formatted {@code "key": "value"} or {@code "key": null}
     */
    private String jsonField(String key, String value) {
        if (value == null) {
            return "\"" + key + "\": null";
        }
        // Escape backslashes and double-quotes to produce valid JSON strings
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + key + "\": \"" + escaped + "\"";
    }

    // -------------------------------------------------------------------------
    // Getters & Setters
    // -------------------------------------------------------------------------

    public String getTicketId()              { return ticketId; }
    public void   setTicketId(String v)      { this.ticketId = v; }

    public String getTitle()                 { return title; }
    public void   setTitle(String v)         { this.title = v; }

    public String getDescription()           { return description; }
    public void   setDescription(String v)   { this.description = v; }

    public String getReportedBy()            { return reportedBy; }
    public void   setReportedBy(String v)    { this.reportedBy = v; }

    public String getAgentName()             { return agentName; }
    public void   setAgentName(String v)     { this.agentName = v; }

    public String getHoldReason()            { return holdReason; }
    public void   setHoldReason(String v)    { this.holdReason = v; }

    public String getResolution()            { return resolution; }
    public void   setResolution(String v)    { this.resolution = v; }

    public String getPriority()              { return priority; }
    public void   setPriority(String v)      { this.priority = v; }

    public String getStateName()             { return stateName; }
    public void   setStateName(String v)     { this.stateName = v; }

    public String getCreatedAt()             { return createdAt; }
    public void   setCreatedAt(String v)     { this.createdAt = v; }

    public String getUpdatedAt()             { return updatedAt; }
    public void   setUpdatedAt(String v)     { this.updatedAt = v; }

    public String getLastMessage()           { return lastMessage; }
    public void   setLastMessage(String v)   { this.lastMessage = v; }
}
