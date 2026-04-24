package com.support.states;

import com.support.context.Ticket;
import com.support.state.TicketState;

/**
 * OpenState — represents a ticket that has just been created and is awaiting assignment.
 *
 * <p>Valid transitions from this state:</p>
 * <ul>
 *   <li>{@link #assign(Ticket, String)} → {@link InProgressState}</li>
 *   <li>{@link #cancel(Ticket)}         → {@link ClosedState}</li>
 * </ul>
 */
public class OpenState implements TicketState {

    /**
     * Assigns the ticket to the given agent and transitions to In Progress.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName name of the agent to assign
     */
    @Override
    public void assign(Ticket ticket, String agentName) {
        System.out.println("Ticket assigned to " + agentName + ". Moving to In Progress.");
        ticket.setState(new InProgressState());
        ticket.setAgentName(agentName);
    }

    /**
     * Cannot place an open ticket on hold before it has been assigned.
     *
     * @param ticket the ticket being acted upon
     * @param reason explanation for the hold (ignored)
     */
    @Override
    public void hold(Ticket ticket, String reason) {
        System.out.println("Error: Ticket must be assigned before it can be put on hold.");
    }

    /**
     * Cannot resume a ticket that is not on hold.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void resume(Ticket ticket) {
        System.out.println("Error: Ticket is not on hold.");
    }

    /**
     * Cannot resolve a ticket that has not been worked on yet.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution resolution text (ignored)
     */
    @Override
    public void resolve(Ticket ticket, String resolution) {
        System.out.println("Error: Ticket must be in progress before resolving.");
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
     * Cancels the ticket while it is still open and transitions to Closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void cancel(Ticket ticket) {
        System.out.println("Ticket cancelled while open.");
        ticket.setState(new ClosedState());
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "OPEN"}
     */
    @Override
    public String getStateName() {
        return "OPEN";
    }
}
