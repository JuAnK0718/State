package com.support.states;

import com.support.context.Ticket;
import com.support.state.TicketState;

/**
 * InProgressState — represents a ticket that is actively being worked on
 * by an assigned agent.
 *
 * <p>Valid transitions from this state:</p>
 * <ul>
 *   <li>{@link #hold(Ticket, String)}    → {@link OnHoldState}</li>
 *   <li>{@link #resolve(Ticket, String)} → {@link ResolvedState}</li>
 *   <li>{@link #cancel(Ticket)}          → {@link ClosedState}</li>
 * </ul>
 */
public class InProgressState implements TicketState {

    /**
     * The ticket is already assigned; prints the current agent name.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName name of the agent (ignored — ticket already assigned)
     */
    @Override
    public void assign(Ticket ticket, String agentName) {
        System.out.println("Ticket is already assigned to " + ticket.getAgentName() + ".");
    }

    /**
     * Places the ticket on hold with the given reason and transitions to On Hold.
     *
     * @param ticket the ticket being acted upon
     * @param reason explanation for the hold
     */
    @Override
    public void hold(Ticket ticket, String reason) {
        System.out.println("Ticket placed on hold. Reason: " + reason);
        ticket.setState(new OnHoldState());
        ticket.setHoldReason(reason);
    }

    /**
     * Cannot resume a ticket that is already in progress.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void resume(Ticket ticket) {
        System.out.println("Error: Ticket is already in progress.");
    }

    /**
     * Resolves the ticket with the provided resolution text and transitions to Resolved.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution description of how the issue was fixed
     */
    @Override
    public void resolve(Ticket ticket, String resolution) {
        System.out.println("Ticket resolved. Resolution: " + resolution);
        ticket.setState(new ResolvedState());
        ticket.setResolution(resolution);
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
     * Cancels the ticket while it is in progress and transitions to Closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void cancel(Ticket ticket) {
        System.out.println("Ticket cancelled while in progress.");
        ticket.setState(new ClosedState());
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "IN_PROGRESS"}
     */
    @Override
    public String getStateName() {
        return "IN_PROGRESS";
    }
}
