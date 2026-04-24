package com.support.context;

import com.support.model.Priority;
import com.support.state.TicketState;
import com.support.states.OpenState;

import java.time.LocalDateTime;

/**
 * Ticket — the Context class in the State design pattern.
 *
 * <p>Holds a reference to the current {@link TicketState} and delegates every
 * lifecycle operation to it. The ticket itself contains no conditional logic
 * about which transitions are valid; that responsibility belongs entirely to
 * the concrete state classes (SRP + OCP).</p>
 */
public class Ticket {

    /** Unique identifier for this ticket. */
    private final String ticketId;

    /** Short description of the reported issue. */
    private final String title;

    /** Detailed description of the reported issue. */
    private final String description;

    /** Name of the user who reported the issue. */
    private final String reportedBy;

    /** Name of the agent currently assigned to this ticket (nullable). */
    private String agentName;

    /** Reason the ticket was placed on hold (nullable). */
    private String holdReason;

    /** Resolution text set when the ticket is resolved (nullable). */
    private String resolution;

    /** Urgency level of this ticket. */
    private final Priority priority;

    /** Timestamp when the ticket was created. */
    private final LocalDateTime createdAt;

    /** Timestamp of the last state change or update. */
    private LocalDateTime updatedAt;

    /** Current state — changes as the ticket progresses through its lifecycle. */
    private TicketState currentState;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a new ticket in the {@link OpenState}.
     *
     * @param ticketId    unique identifier
     * @param title       short description of the issue
     * @param description detailed description of the issue
     * @param reportedBy  name of the user who reported the issue
     * @param priority    urgency level
     */
    public Ticket(String ticketId, String title, String description,
                  String reportedBy, Priority priority) {
        this.ticketId     = ticketId;
        this.title        = title;
        this.description  = description;
        this.reportedBy   = reportedBy;
        this.priority     = priority;
        this.createdAt    = LocalDateTime.now();
        this.updatedAt    = LocalDateTime.now();
        this.currentState = new OpenState();
    }

    // -------------------------------------------------------------------------
    // State management
    // -------------------------------------------------------------------------

    /**
     * Replaces the current state and records the update timestamp.
     * Called exclusively by concrete state classes.
     *
     * @param state the new state to transition to
     */
    public void setState(TicketState state) {
        this.currentState = state;
        this.updatedAt    = LocalDateTime.now();
    }

    /**
     * Returns the current state object.
     *
     * @return current {@link TicketState}
     */
    public TicketState getState() {
        return currentState;
    }

    /**
     * Returns the human-readable name of the current state.
     *
     * @return state name (e.g., {@code "OPEN"}, {@code "IN_PROGRESS"})
     */
    public String getStateName() {
        return currentState.getStateName();
    }

    // -------------------------------------------------------------------------
    // State-delegating lifecycle methods
    // -------------------------------------------------------------------------

    /**
     * Assigns the ticket to the given agent.
     * Delegates to {@link TicketState#assign(Ticket, String)}.
     *
     * @param agentName name of the agent to assign
     */
    public void assign(String agentName) {
        currentState.assign(this, agentName);
    }

    /**
     * Places the ticket on hold with the given reason.
     * Delegates to {@link TicketState#hold(Ticket, String)}.
     *
     * @param reason explanation for the hold
     */
    public void hold(String reason) {
        currentState.hold(this, reason);
    }

    /**
     * Resumes the ticket from an on-hold state.
     * Delegates to {@link TicketState#resume(Ticket)}.
     */
    public void resume() {
        currentState.resume(this);
    }

    /**
     * Resolves the ticket with the provided resolution text.
     * Delegates to {@link TicketState#resolve(Ticket, String)}.
     *
     * @param resolution description of how the issue was fixed
     */
    public void resolve(String resolution) {
        currentState.resolve(this, resolution);
    }

    /**
     * Closes the ticket.
     * Delegates to {@link TicketState#close(Ticket)}.
     */
    public void close() {
        currentState.close(this);
    }

    /**
     * Cancels the ticket.
     * Delegates to {@link TicketState#cancel(Ticket)}.
     */
    public void cancel() {
        currentState.cancel(this);
    }

    // -------------------------------------------------------------------------
    // Getters (read-only fields)
    // -------------------------------------------------------------------------

    /** @return unique ticket identifier */
    public String getTicketId()    { return ticketId; }

    /** @return short description of the issue */
    public String getTitle()       { return title; }

    /** @return detailed description of the issue */
    public String getDescription() { return description; }

    /** @return name of the user who reported the issue */
    public String getReportedBy()  { return reportedBy; }

    /** @return urgency level */
    public Priority getPriority()  { return priority; }

    /** @return timestamp when the ticket was created */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /** @return timestamp of the last update */
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // -------------------------------------------------------------------------
    // Getters & Setters (mutable fields)
    // -------------------------------------------------------------------------

    /** @return name of the assigned agent, or {@code null} if unassigned */
    public String getAgentName() { return agentName; }

    /**
     * Sets the assigned agent name.
     *
     * @param agentName agent name, or {@code null} to clear
     */
    public void setAgentName(String agentName) { this.agentName = agentName; }

    /** @return reason the ticket is on hold, or {@code null} */
    public String getHoldReason() { return holdReason; }

    /**
     * Sets the hold reason.
     *
     * @param holdReason explanation for the hold, or {@code null} to clear
     */
    public void setHoldReason(String holdReason) { this.holdReason = holdReason; }

    /** @return resolution text, or {@code null} if not yet resolved */
    public String getResolution() { return resolution; }

    /**
     * Sets the resolution text.
     *
     * @param resolution description of how the issue was fixed
     */
    public void setResolution(String resolution) { this.resolution = resolution; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    /**
     * Returns a clean, formatted summary of this ticket.
     *
     * @return multi-line string representation
     */
    @Override
    public String toString() {
        return "========================================\n"
             + "  Ticket ID   : " + ticketId + "\n"
             + "  Title       : " + title + "\n"
             + "  Description : " + description + "\n"
             + "  Reported By : " + reportedBy + "\n"
             + "  Priority    : " + priority.getLabel() + "\n"
             + "  State       : " + getStateName() + "\n"
             + "  Agent       : " + (agentName  != null ? agentName  : "Unassigned") + "\n"
             + "  Hold Reason : " + (holdReason != null ? holdReason : "N/A") + "\n"
             + "  Resolution  : " + (resolution != null ? resolution : "N/A") + "\n"
             + "  Created At  : " + createdAt + "\n"
             + "  Updated At  : " + updatedAt + "\n"
             + "========================================";
    }
}
