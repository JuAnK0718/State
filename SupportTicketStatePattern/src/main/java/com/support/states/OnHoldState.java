package com.support.states;

import com.support.context.Ticket;
import com.support.state.TicketState;

/**
 * OnHoldState — represents a ticket that is paused, waiting for additional
 * information or customer feedback before work can resume.
 *
 * <p>Valid transitions from this state:</p>
 * <ul>
 *   <li>{@link #resume(Ticket)} → {@link InProgressState}</li>
 *   <li>{@link #cancel(Ticket)} → {@link ClosedState}</li>
 * </ul>
 */
public class OnHoldState implements TicketState {

    /**
     * Cannot reassign a ticket that is currently on hold.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName name of the agent (ignored)
     */
    @Override
    public void assign(Ticket ticket, String agentName) {
        System.out.println("Error: Ticket is on hold and cannot be reassigned.");
    }

    /**
     * Ticket is already on hold; no transition performed.
     *
     * @param ticket the ticket being acted upon
     * @param reason explanation for the hold (ignored)
     */
    @Override
    public void hold(Ticket ticket, String reason) {
        System.out.println("Ticket is already on hold.");
    }

    /**
     * Resumes work on the ticket and transitions back to In Progress.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void resume(Ticket ticket) {
        System.out.println("Ticket resumed. Returning to In Progress.");
        ticket.setState(new InProgressState());
    }

    /**
     * Cannot resolve a ticket that is on hold; it must be resumed first.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution resolution text (ignored)
     */
    @Override
    public void resolve(Ticket ticket, String resolution) {
        System.out.println("Error: Resume the ticket before resolving.");
    }

    /**
     * Cannot close a ticket that has not been resolved yet.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void close(Ticket ticket) {
        System.out.println("Error: Ticket must be resolved before closing.");
    }

    /**
     * Cancels the ticket while it is on hold and transitions to Closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void cancel(Ticket ticket) {
        System.out.println("Ticket cancelled while on hold.");
        ticket.setState(new ClosedState());
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "ON_HOLD"}
     */
    @Override
    public String getStateName() {
        return "ON_HOLD";
    }
}
