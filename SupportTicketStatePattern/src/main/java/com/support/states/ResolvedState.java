package com.support.states;

import com.support.context.Ticket;
import com.support.state.TicketState;

/**
 * ResolvedState — represents a ticket whose issue has been fixed and is
 * awaiting final closure confirmation.
 *
 * <p>Valid transitions from this state:</p>
 * <ul>
 *   <li>{@link #close(Ticket)} → {@link ClosedState}</li>
 * </ul>
 */
public class ResolvedState implements TicketState {

    /**
     * Cannot assign a ticket that is already resolved.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName name of the agent (ignored)
     */
    @Override
    public void assign(Ticket ticket, String agentName) {
        System.out.println("Error: Ticket is already resolved.");
    }

    /**
     * Cannot place a resolved ticket on hold.
     *
     * @param ticket the ticket being acted upon
     * @param reason explanation for the hold (ignored)
     */
    @Override
    public void hold(Ticket ticket, String reason) {
        System.out.println("Error: Resolved ticket cannot be put on hold.");
    }

    /**
     * Cannot resume a ticket that is resolved, not on hold.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void resume(Ticket ticket) {
        System.out.println("Error: Ticket is resolved, not on hold.");
    }

    /**
     * Ticket is already resolved; no transition performed.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution resolution text (ignored)
     */
    @Override
    public void resolve(Ticket ticket, String resolution) {
        System.out.println("Ticket is already resolved.");
    }

    /**
     * Closes the ticket successfully and transitions to Closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void close(Ticket ticket) {
        System.out.println("Ticket closed successfully.");
        ticket.setState(new ClosedState());
    }

    /**
     * Cannot cancel a resolved ticket; it must be closed instead.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void cancel(Ticket ticket) {
        System.out.println("Error: Resolved ticket cannot be cancelled. Please close it instead.");
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "RESOLVED"}
     */
    @Override
    public String getStateName() {
        return "RESOLVED";
    }
}
