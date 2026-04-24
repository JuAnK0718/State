package com.support.state;

import com.support.context.Ticket;

/**
 * TicketState — State interface for the State design pattern.
 *
 * <p>Each concrete state class implements this interface and encapsulates
 * the behaviour associated with a particular lifecycle stage of a {@link Ticket}.
 * Adding a new state requires only a new implementation of this interface
 * (Open/Closed Principle). Each state class is solely responsible for its own
 * transition logic (Single Responsibility Principle).</p>
 */
public interface TicketState {

    /**
     * Assigns the ticket to the specified agent.
     * Typically valid only from the Open state; transitions to In Progress.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName name of the agent to assign
     */
    void assign(Ticket ticket, String agentName);

    /**
     * Places the ticket on hold with the given reason.
     * Typically valid only from the In Progress state.
     *
     * @param ticket the ticket being acted upon
     * @param reason explanation for the hold
     */
    void hold(Ticket ticket, String reason);

    /**
     * Resumes a ticket that is currently on hold, returning it to In Progress.
     *
     * @param ticket the ticket being acted upon
     */
    void resume(Ticket ticket);

    /**
     * Marks the ticket as resolved with the provided resolution text.
     * Typically valid only from the In Progress state.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution description of how the issue was fixed
     */
    void resolve(Ticket ticket, String resolution);

    /**
     * Closes the ticket permanently.
     * Typically valid only from the Resolved state.
     *
     * @param ticket the ticket being acted upon
     */
    void close(Ticket ticket);

    /**
     * Cancels the ticket, moving it directly to Closed.
     * Valid from Open, In Progress, and On Hold states.
     *
     * @param ticket the ticket being acted upon
     */
    void cancel(Ticket ticket);

    /**
     * Returns the human-readable name of this state.
     *
     * @return state name constant (e.g., {@code "OPEN"}, {@code "IN_PROGRESS"})
     */
    String getStateName();
}
